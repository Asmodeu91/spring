package com.hotel.booking.service.impl;

import com.hotel.booking.dto.AvailabilityRequestDTO;
import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.BookingStatisticsDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.dto.RoomDTO;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.entity.User;
import com.hotel.booking.exception.BookingException;
import com.hotel.booking.exception.ErrorCode;
import com.hotel.booking.exception.ResourceNotFoundException;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.repository.UserRepository;
import com.hotel.booking.service.BookingServiceInterface;
import com.hotel.booking.service.HotelServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of BookingServiceInterface for managing hotel bookings.
 *
 * Implements idempotent, two-step saga:
 * 1) Create PENDING booking locally
 * 2) Confirm availability in Hotel Service (temporary hold)
 * 3) Finalize booking in Hotel Service (mark BookingRecord CONFIRMED)
 * 4) If finalize succeeds -> set booking to CONFIRMED and increment times_booked
 * 5) On any failure -> compensate (release), try next candidate or set CANCELLED
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingServiceInterface {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final HotelServiceClient hotelServiceClient;

    @Override
    public BookingResponseDTO createBooking(BookingRequestDTO request, String username, String idempotencyKey) {
        if (username == null || username.isBlank()) {
            throw new ResourceNotFoundException("User not authenticated");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateBookingRequest(request);

        // Use provided idempotency key or generate a new one
        String correlationId = (idempotencyKey != null && !idempotencyKey.isBlank())
                ? idempotencyKey
                : UUID.randomUUID().toString();

        // Idempotency: return existing booking if correlationId already exists
        Optional<Booking> existing = bookingRepository.findByCorrelationId(correlationId);
        if (existing.isPresent()) {
            log.info("Idempotent request detected, returning existing booking with correlationId={}", correlationId);
            return convertToDTO(existing.get());
        }

        // Create PENDING booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoomId(request.getRoomId());
        booking.setHotelId(request.getHotelId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus("PENDING");
        booking.setGuestCount(request.getGuestCount() != null ? request.getGuestCount() : 1);
        booking.setSpecialRequests(request.getSpecialRequests());
        booking.setCorrelationId(correlationId);
        booking.setTotalPrice(request.getTotalPrice());
        booking.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");

        Booking savedBooking = bookingRepository.save(booking);

        // Candidate rooms: if explicit room and not autoSelect, use it; else query available and fall back to recommended
        List<Long> candidates = new ArrayList<>();
        if (request.getRoomId() != null && !Boolean.TRUE.equals(request.getAutoSelect())) {
            candidates.add(request.getRoomId());
        } else {
            try {
                List<RoomDTO> available = hotelServiceClient.getAvailableRooms(
                        request.getHotelId(), request.getStartDate(), request.getEndDate());
                if (available != null) {
                    candidates.addAll(available.stream().map(RoomDTO::getId).collect(Collectors.toList()));
                }
            } catch (Exception e) {
                log.warn("Failed to fetch available rooms for hotel {}: {}", request.getHotelId(), e.getMessage());
            }
            if (candidates.isEmpty()) {
                try {
                    List<RoomDTO> recommended = hotelServiceClient.getRecommendedRooms(request.getHotelId());
                    if (recommended != null) {
                        candidates.addAll(recommended.stream().map(RoomDTO::getId).collect(Collectors.toList()));
                    }
                } catch (Exception e) {
                    log.warn("Failed to fetch recommended rooms for hotel {}: {}", request.getHotelId(), e.getMessage());
                }
            }
        }

        boolean confirmed = false;
        Long lastTriedRoomId = null;

        for (Long roomId : candidates) {
            lastTriedRoomId = roomId;
            AvailabilityRequestDTO availReq = AvailabilityRequestDTO.builder()
                    .correlationId(correlationId)
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .guestCount(request.getGuestCount())
                    .bookingId(savedBooking.getId())
                    .build();
            try {
                RoomAvailabilityDTO resp = hotelServiceClient.confirmAvailability(roomId, availReq);
                if (resp != null && resp.isAvailable()) {
                    // Two-step: finalize at Hotel Service first
                    try {
                        hotelServiceClient.finalizeBooking(roomId, correlationId);

                        // Now confirm locally
                        savedBooking.setRoomId(roomId);
                        savedBooking.setStatus("CONFIRMED");
                        savedBooking.setConfirmedAt(LocalDateTime.now());
                        bookingRepository.save(savedBooking);

                        // Update room popularity best-effort
                        try {
                            hotelServiceClient.incrementTimesBooked(roomId);
                        } catch (Exception ex) {
                            log.warn("Failed to increment times_booked for room {}: {}", roomId, ex.getMessage());
                        }

                        confirmed = true;
                        break;
                    } catch (Exception finalizeEx) {
                        log.warn("Finalize booking failed for room {}: {}. Releasing and trying next.",
                                roomId, finalizeEx.getMessage());
                        try {
                            hotelServiceClient.releaseRoom(roomId, correlationId);
                        } catch (Exception releaseEx) {
                            log.warn("Failed to release room {} for correlation {} after finalize failure: {}",
                                    roomId, correlationId, releaseEx.getMessage());
                        }
                    }
                } else {
                    log.info("Room {} not available: {}", roomId, (resp != null ? resp.getMessage() : "null response"));
                }
            } catch (Exception e) {
                log.warn("Error confirming availability for room {}: {}", roomId, e.getMessage());
            }
        }

        if (!confirmed) {
            savedBooking.setStatus("CANCELLED");
            savedBooking.setCancelledAt(LocalDateTime.now());
            bookingRepository.save(savedBooking);

            // Try to release last tried room lock (best-effort)
            if (lastTriedRoomId != null) {
                try {
                    hotelServiceClient.releaseRoom(lastTriedRoomId, correlationId);
                } catch (Exception e) {
                    log.warn("Failed to release room {} for correlation {}: {}", lastTriedRoomId, correlationId, e.getMessage());
                }
            }
        }

        return convertToDTO(savedBooking);
    }

    /**
     * Validates booking request for date correctness and constraints.
     *
     * @param request the booking request to validate
     * @throws BookingException if validation fails
     */
    private void validateBookingRequest(BookingRequestDTO request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new BookingException(ErrorCode.INVALID_BOOKING_DATES, "Start and end dates are required");
        }
        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new BookingException(ErrorCode.INVALID_BOOKING_DATES, "Start date cannot be in the past");
        }
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new BookingException(ErrorCode.INVALID_BOOKING_DATES, "End date must be after start date");
        }
        if (request.getGuestCount() != null && request.getGuestCount() <= 0) {
            throw new BookingException(ErrorCode.INVALID_BOOKING_DATES, "Guest count must be positive");
        }
        // Max booking duration: 30 days
        long durationDays = java.time.temporal.ChronoUnit.DAYS.between(
                request.getStartDate(), request.getEndDate());
        if (durationDays > 30) {
            throw new BookingException(ErrorCode.INVALID_BOOKING_DATES, "Booking duration cannot exceed 30 days");
        }
    }

    @Override
    public BookingResponseDTO getBooking(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (!booking.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            throw new IllegalAccessError("Access denied to this booking");
        }

        return convertToDTO(booking);
    }

    @Override
    public List<BookingResponseDTO> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return bookingRepository.findByUserId(user.getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<BookingResponseDTO> getUserBookingsWithFilters(
            String username, String status, LocalDate startDate,
            LocalDate endDate, Long hotelId, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Booking> bookings = bookingRepository.findUserBookingsWithFilters(
                user.getId(), status, startDate, endDate, hotelId, pageable);
        return bookings.map(this::convertToDTO);
    }

    @Override
    public BookingResponseDTO cancelBooking(Long id, String username, String reason) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (!booking.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            throw new IllegalAccessError("Access denied to this booking");
        }

        if (!booking.isCancellable()) {
            throw new BookingException(ErrorCode.BOOKING_NOT_CANCELLABLE, "This booking cannot be cancelled");
        }

        booking.setStatus("CANCELLED");
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(reason);
        Booking cancelledBooking = bookingRepository.save(booking);

        if (cancelledBooking.getRoomId() != null && cancelledBooking.getCorrelationId() != null) {
            try {
                hotelServiceClient.releaseRoom(cancelledBooking.getRoomId(), cancelledBooking.getCorrelationId());
            } catch (Exception e) {
                log.warn("Failed to release room {} for correlation {}: {}",
                        cancelledBooking.getRoomId(), cancelledBooking.getCorrelationId(), e.getMessage());
            }
        }

        return convertToDTO(cancelledBooking);
    }

    @Override
    public BookingStatisticsDTO getUserBookingStatistics(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Booking> bookings = bookingRepository.findByUserId(user.getId());
        long totalBookings = bookings.size();
        long confirmedBookings = bookings.stream().filter(b -> "CONFIRMED".equals(b.getStatus())).count();
        long completedBookings = bookings.stream().filter(b -> "COMPLETED".equals(b.getStatus())).count();
        long cancelledBookings = bookings.stream().filter(b -> "CANCELLED".equals(b.getStatus())).count();

        Double totalSpent = bookings.stream()
                .map(Booking::getTotalPrice)
                .reduce(0.0, (a, b) -> a + (b != null ? b : 0));

        return BookingStatisticsDTO.builder()
                .totalBookings(totalBookings)
                .confirmedBookings(confirmedBookings)
                .completedBookings(completedBookings)
                .cancelledBookings(cancelledBookings)
                .build();
    }

    @Override
    public BookingStatisticsDTO getSystemBookingStatistics() {
        List<Booking> allBookings = bookingRepository.findAll();
        long totalBookings = allBookings.size();
        long confirmedBookings = allBookings.stream().filter(b -> "CONFIRMED".equals(b.getStatus())).count();
        long completedBookings = allBookings.stream().filter(b -> "COMPLETED".equals(b.getStatus())).count();
        long cancelledBookings = allBookings.stream().filter(b -> "CANCELLED".equals(b.getStatus())).count();

        Double totalSpent = allBookings.stream()
                .map(Booking::getTotalPrice)
                .reduce(0.0, (a, b) -> a + (b != null ? b : 0));

        return BookingStatisticsDTO.builder()
                .totalBookings(totalBookings)
                .confirmedBookings(confirmedBookings)
                .completedBookings(completedBookings)
                .cancelledBookings(cancelledBookings)
                .build();
    }

    @Override
    public Page<BookingResponseDTO> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable).map(this::convertToDTO);
    }

    /**
     * Converts Booking entity to BookingResponseDTO.
     */
    private BookingResponseDTO convertToDTO(Booking booking) {
        return BookingResponseDTO.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .roomId(booking.getRoomId())
                .hotelId(booking.getHotelId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .status(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .currency(booking.getCurrency())
                .guestCount(booking.getGuestCount())
                .specialRequests(booking.getSpecialRequests())
                .correlationId(booking.getCorrelationId())
                .confirmedAt(booking.getConfirmedAt())
                .cancelledAt(booking.getCancelledAt())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .durationDays(booking.getDurationInDays())
                .build();
    }
}
