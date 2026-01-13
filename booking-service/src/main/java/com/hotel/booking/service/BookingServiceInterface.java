package com.hotel.booking.service;

import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.BookingStatisticsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for booking management operations.
 *
 * Defines business logic for creating, managing, and retrieving bookings.
 * Handles interactions with Hotel Service for availability confirmation
 * and implements compensating transactions for failure scenarios.
 */
public interface BookingServiceInterface {

    /**
     * Creates a new booking with optional auto-selection of room.
     *
     * Process:
     * 1. Validate booking request
     * 2. Create booking in PENDING status
     * 3. Request availability confirmation from Hotel Service
     * 4. On success: transition to CONFIRMED
     * 5. On failure: transition to CANCELLED and execute compensation
     *
     * Args:
     *     request: Booking request with dates and room details
     *     username: Username of the guest
     *
     * Returns:
     *     BookingResponseDTO with assigned ID and status
     *
     * Raises:
     *     ValidationException if request is invalid
     *     RoomNotAvailableException if room cannot be booked
     */
    BookingResponseDTO createBooking(BookingRequestDTO request, String username, String idempotencyKey);

    /**
     * Retrieves a specific booking by ID.
     *
     * Args:
     *     id: Booking ID
     *     username: Username to verify ownership
     *
     * Returns:
     *     BookingResponseDTO
     *
     * Raises:
     *     EntityNotFoundException if booking not found
     *     AccessDeniedException if user doesn't own the booking
     */
    BookingResponseDTO getBooking(Long id, String username);

    /**
     * Retrieves all bookings for a user.
     *
     * Args:
     *     username: Username of the guest
     *
     * Returns:
     *     List of BookingResponseDTOs
     */
    List<BookingResponseDTO> getUserBookings(String username);

    /**
     * Retrieves user bookings with pagination and filtering.
     *
     * Args:
     *     username: Username of the guest
     *     pageable: Pagination information
     *     status: Optional booking status filter
     *     startDate: Optional start date filter
     *     endDate: Optional end date filter
     *     hotelId: Optional hotel ID filter
     *
     * Returns:
     *     Page of BookingResponseDTOs
     */
    Page<BookingResponseDTO> getUserBookingsWithFilters(
            String username, String status, LocalDate startDate,
            LocalDate endDate, Long hotelId, Pageable pageable);

    /**
     * Cancels an existing booking.
     *
     * Process:
     * 1. Verify booking exists and is cancellable
     * 2. Execute compensation with Hotel Service to release room
     * 3. Transition booking to CANCELLED status
     *
     * Args:
     *     id: Booking ID
     *     username: Username of the guest
     *     reason: Cancellation reason
     *
     * Returns:
     *     BookingResponseDTO with CANCELLED status
     *
     * Raises:
     *     EntityNotFoundException if booking not found
     *     IllegalStateException if booking cannot be cancelled
     */
    BookingResponseDTO cancelBooking(Long id, String username, String reason);

    /**
     * Retrieves booking statistics for a user.
     *
     * Args:
     *     username: Username of the guest
     *
     * Returns:
     *     BookingStatisticsDTO with aggregated metrics
     */
    BookingStatisticsDTO getUserBookingStatistics(String username);

    /**
     * Retrieves system-wide booking statistics.
     *
     * Returns:
     *     BookingStatisticsDTO with system metrics
     */
    BookingStatisticsDTO getSystemBookingStatistics();

    /**
     * Retrieves all bookings with pagination (admin only).
     *
     * Args:
     *     pageable: Pagination information
     *
     * Returns:
     *     Page of BookingResponseDTOs
     */
    Page<BookingResponseDTO> getAllBookings(Pageable pageable);
}
