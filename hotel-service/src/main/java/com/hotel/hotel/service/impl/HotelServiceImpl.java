package com.hotel.hotel.service.impl;

import com.hotel.hotel.dto.*;
import com.hotel.hotel.entity.BookingRecord;
import com.hotel.hotel.entity.Hotel;
import com.hotel.hotel.entity.Room;
import com.hotel.hotel.exception.ResourceNotFoundException;
import com.hotel.hotel.exception.RoomNotAvailableException;
import com.hotel.hotel.mapper.HotelMapper;
import com.hotel.hotel.mapper.RoomMapper;
import com.hotel.hotel.repository.BookingRecordRepository;
import com.hotel.hotel.repository.HotelRepository;
import com.hotel.hotel.repository.RoomRepository;
import com.hotel.hotel.service.HotelService;
import com.hotel.hotel.validation.HotelValidator;
import com.hotel.hotel.validation.RoomValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRecordRepository bookingRecordRepository;
    private final HotelMapper hotelMapper;
    private final RoomMapper roomMapper;
    private final HotelValidator hotelValidator;
    private final RoomValidator roomValidator;

    @Override
    @Transactional
    public HotelDTO createHotel(HotelDTO hotelDTO) {
        log.info("Creating hotel: {}", hotelDTO.getName());

        // Валидация данных отеля
        hotelValidator.validateHotel(hotelDTO);

        Hotel hotel = hotelMapper.toEntity(hotelDTO);
        Hotel saved = hotelRepository.save(hotel);

        log.info("Hotel created with ID: {}", saved.getId());
        return hotelMapper.toDTO(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"hotels", "availableRooms", "recommendedRooms"}, allEntries = true)
    public RoomDTO createRoom(RoomDTO roomDTO) {
        log.info("Creating room: {} in hotel: {}", roomDTO.getNumber(), roomDTO.getHotelId());

        // Валидация данных комнаты
        roomValidator.validateRoom(roomDTO);

        // Проверка существования отеля
        Hotel hotel = hotelRepository.findById(roomDTO.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

        // Проверка уникальности номера комнаты в отеле
        if (roomRepository.existsByNumberAndHotelId(roomDTO.getNumber(), roomDTO.getHotelId())) {
            throw new RoomNotAvailableException("Room number already exists in this hotel");
        }

        Room room = roomMapper.toEntity(roomDTO);
        room.setHotel(hotel);
        room.setAvailable(true);
        room.setTimesBooked(0L);

        Room saved = roomRepository.save(room);

        log.info("Room created with ID: {}", saved.getId());
        return roomMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDTO> getAllAvailableRooms() {
        log.info("Getting all available rooms");
        
        List<Room> rooms = roomRepository.findByAvailableTrue();
        
        return rooms.stream()
                .map(roomMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "availableRooms", key = "#hotelId + '-' + #startDate + '-' + #endDate")
    public List<RoomDTO> getAvailableRooms(Long hotelId, LocalDate startDate, LocalDate endDate) {
        log.info("Getting available rooms for hotel: {}, dates: {} to {}",
                hotelId, startDate, endDate);

        // Проверка корректности дат
        if (startDate.isAfter(endDate) || startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date range");
        }

        List<Room> availableRooms = roomRepository.findAvailableRooms(hotelId, startDate, endDate);

        return availableRooms.stream()
                .map(roomMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "recommendedRooms")
    public List<RoomDTO> getRecommendedRooms() {
        log.info("Getting recommended rooms (sorted by times_booked)");

        List<Room> rooms = roomRepository.findByAvailableTrue();

        // Сортировка по times_booked (возрастание), при равенстве - по id
        List<Room> sortedRooms = rooms.stream()
                .sorted(Comparator
                        .comparing(Room::getTimesBooked)
                        .thenComparing(Room::getId))
                .collect(Collectors.toList());

        return sortedRooms.stream()
                .map(roomMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoomAvailabilityDTO confirmAvailability(Long roomId, AvailabilityRequestDTO request) {
        log.info("Confirming availability for room {} with correlationId: {}",
                roomId, request.getCorrelationId());

        // Проверка идемпотентности
        bookingRecordRepository.findByCorrelationId(request.getCorrelationId())
                .ifPresent(record -> {
                    log.info("Request already processed with correlationId: {}", request.getCorrelationId());
                    throw new RoomNotAvailableException("Request already processed");
                });

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        // Проверка доступности комнаты
        if (!room.getAvailable()) {
            throw new RoomNotAvailableException("Room is not available");
        }

        // Проверка пересечения дат
        List<BookingRecord> overlappingBookings = bookingRecordRepository
                .findByRoomIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        roomId, request.getEndDate(), request.getStartDate());

        if (!overlappingBookings.isEmpty()) {
            // Проверяем, есть ли среди них PENDING записи с другим correlationId
            boolean hasPendingConflict = overlappingBookings.stream()
                    .anyMatch(b -> "PENDING".equals(b.getStatus()) &&
                            !b.getCorrelationId().equals(request.getCorrelationId()));

            if (hasPendingConflict) {
                throw new RoomNotAvailableException("Room has pending reservations");
            }

            // Проверяем подтвержденные бронирования
            boolean hasConfirmedConflict = overlappingBookings.stream()
                    .anyMatch(b -> "CONFIRMED".equals(b.getStatus()));

            if (hasConfirmedConflict) {
                throw new RoomNotAvailableException("Room already booked for selected dates");
            }
        }

        // Создаем временную запись о бронировании
        BookingRecord bookingRecord = new BookingRecord();
        bookingRecord.setCorrelationId(request.getCorrelationId());
        bookingRecord.setRoomId(roomId);
        bookingRecord.setStartDate(request.getStartDate());
        bookingRecord.setEndDate(request.getEndDate());
        bookingRecord.setStatus("PENDING");
        bookingRecord.setBookingId(request.getBookingId());
        bookingRecord.setCreatedAt(java.time.LocalDateTime.now());

        bookingRecordRepository.save(bookingRecord);

        log.info("Availability confirmed for room {} with correlationId: {}",
                roomId, request.getCorrelationId());

        return new RoomAvailabilityDTO(true, "Room available", request.getCorrelationId());
    }

    @Override
    @Transactional
    public void releaseRoom(Long roomId, String correlationId) {
        log.info("Releasing room {} for correlationId: {}", roomId, correlationId);

        bookingRecordRepository.findByCorrelationId(correlationId)
                .ifPresentOrElse(
                        record -> {
                            if ("PENDING".equals(record.getStatus())) {
                                bookingRecordRepository.delete(record);
                                log.info("Released room {} for correlationId: {}", roomId, correlationId);
                            } else {
                                log.info("Record for correlationId {} is not PENDING, status: {}",
                                        correlationId, record.getStatus());
                            }
                        },
                        () -> log.warn("No record found for correlationId: {}", correlationId)
                );
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "availableRooms", allEntries = true),
            @CacheEvict(value = "recommendedRooms", allEntries = true)
    })
    public void finalizeBooking(Long roomId, String correlationId) {
        log.info("Finalizing booking for room {} with correlationId: {}", roomId, correlationId);

        BookingRecord record = bookingRecordRepository.findByCorrelationId(correlationId)
                .orElseThrow(() -> new RuntimeException("Booking record not found for correlationId: " + correlationId));

        if (!"PENDING".equals(record.getStatus())) {
            throw new RuntimeException("Cannot finalize booking with status: " + record.getStatus());
        }

        // Update booking record status from PENDING to CONFIRMED
        record.setStatus("CONFIRMED");
        bookingRecordRepository.save(record);

        log.info("Booking finalized for room {} with correlationId: {}", roomId, correlationId);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "roomDetails", key = "#roomId"),
            @CacheEvict(value = "availableRooms", allEntries = true),
            @CacheEvict(value = "recommendedRooms", allEntries = true)
    })
    public void incrementTimesBooked(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        room.setTimesBooked(room.getTimesBooked() + 1);
        roomRepository.save(room);

        log.info("Incremented times_booked for room {} to {}",
                roomId, room.getTimesBooked());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "roomDetails", key = "#id")
    public RoomDTO getRoomById(Long id) {
        log.info("Getting room by ID: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        return roomMapper.toDTO(room);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDTO> getRoomsByHotel(Long hotelId) {
        log.info("Getting rooms for hotel: {}", hotelId);

        List<Room> rooms = roomRepository.findByHotelId(hotelId);

        return rooms.stream()
                .map(roomMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "hotels")
    public List<HotelDTO> getAllHotels() {
        log.info("Getting all hotels");

        List<Hotel> hotels = hotelRepository.findAll();

        return hotels.stream()
                .map(hotelMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HotelDTO> getHotels(Pageable pageable) {
        log.info("Getting hotels with pagination");

        Page<Hotel> hotels = hotelRepository.findAll(pageable);

        return hotels.map(hotelMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public HotelDTO getHotelById(Long id) {
        log.info("Getting hotel by ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

        return hotelMapper.toDTO(hotel);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"hotels", "availableRooms", "recommendedRooms"}, allEntries = true)
    public HotelDTO updateHotel(Long id, HotelDTO hotelDTO) {
        log.info("Updating hotel with ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

        hotel.setName(hotelDTO.getName());
        hotel.setAddress(hotelDTO.getAddress());

        Hotel updated = hotelRepository.save(hotel);

        return hotelMapper.toDTO(updated);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "roomDetails", key = "#id"),
            @CacheEvict(value = "availableRooms", allEntries = true),
            @CacheEvict(value = "recommendedRooms", allEntries = true)
    })
    public RoomDTO updateRoom(Long id, RoomDTO roomDTO) {
        log.info("Updating room with ID: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        // Проверяем, изменился ли номер комнаты
        if (!room.getNumber().equals(roomDTO.getNumber())) {
            if (roomRepository.existsByNumberAndHotelId(roomDTO.getNumber(), room.getHotel().getId())) {
                throw new RoomNotAvailableException("Room number already exists in this hotel");
            }
        }

        room.setNumber(roomDTO.getNumber());
        room.setAvailable(roomDTO.getAvailable());
        room.setType(roomDTO.getType());
        room.setPrice(roomDTO.getPrice());
        room.setCapacity(roomDTO.getCapacity());
        room.setDescription(roomDTO.getDescription());

        Room updated = roomRepository.save(room);

        return roomMapper.toDTO(updated);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"hotels", "availableRooms", "recommendedRooms"}, allEntries = true)
    public void deleteHotel(Long id) {
        log.info("Deleting hotel with ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

        // Проверяем, есть ли комнаты в отеле
        long roomCount = roomRepository.countByHotelId(id);
        if (roomCount > 0) {
            throw new IllegalStateException("Cannot delete hotel with existing rooms");
        }

        hotelRepository.delete(hotel);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "roomDetails", key = "#id"),
            @CacheEvict(value = "availableRooms", allEntries = true),
            @CacheEvict(value = "recommendedRooms", allEntries = true)
    })
    public void deleteRoom(Long id) {
        log.info("Deleting room with ID: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));

        // Проверяем, есть ли активные бронирования
        List<BookingRecord> activeBookings = bookingRecordRepository
                .findByRoomIdAndStatusIn(id, List.of("PENDING", "CONFIRMED"));

        if (!activeBookings.isEmpty()) {
            throw new IllegalStateException("Cannot delete room with active bookings");
        }

        roomRepository.delete(room);
    }

    @Override
    @Transactional(readOnly = true)
    public HotelStatisticsDTO getStatistics(Long hotelId, LocalDate fromDate, LocalDate toDate) {
        log.info("Getting statistics for hotel: {}, from: {} to: {}",
                hotelId, fromDate, toDate);

        HotelStatisticsDTO stats = new HotelStatisticsDTO();

        if (hotelId != null) {
            // Статистика для конкретного отеля
            Hotel hotel = hotelRepository.findById(hotelId)
                    .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

            stats.setHotelId(hotelId);
            stats.setHotelName(hotel.getName());

            // Общее количество комнат
            long totalRooms = roomRepository.countByHotelId(hotelId);
            stats.setTotalRooms(totalRooms);

            // Доступные комнаты
            long availableRooms = roomRepository.countByHotelIdAndAvailableTrue(hotelId);
            stats.setAvailableRooms(availableRooms);

            // Коэффициент занятости
            double occupancyRate = totalRooms > 0 ?
                    (double) (totalRooms - availableRooms) / totalRooms * 100 : 0;
            stats.setOccupancyRate(Math.round(occupancyRate * 100.0) / 100.0);

            // Статистика по комнатам
            List<Room> rooms = roomRepository.findByHotelId(hotelId);

            // Наиболее и наименее популярные комнаты
            rooms.stream()
                    .max(Comparator.comparing(Room::getTimesBooked))
                    .ifPresent(room -> {
                        stats.setMostPopularRoomId(room.getId());
                        stats.setMostPopularRoomNumber(room.getNumber());
                        stats.setMostPopularRoomBookings(room.getTimesBooked());
                    });

            rooms.stream()
                    .min(Comparator.comparing(Room::getTimesBooked))
                    .ifPresent(room -> {
                        stats.setLeastPopularRoomId(room.getId());
                        stats.setLeastPopularRoomNumber(room.getNumber());
                        stats.setLeastPopularRoomBookings(room.getTimesBooked());
                    });

            // Статистика по бронированиям за период
            if (fromDate != null && toDate != null) {
                long bookingsInPeriod = bookingRecordRepository.countByRoomHotelIdAndCreatedAtBetween(
                        hotelId, fromDate.atStartOfDay(), toDate.plusDays(1).atStartOfDay());
                stats.setBookingsInPeriod(bookingsInPeriod);
            }
        } else {
            // Общая статистика по всем отелям
            long totalHotels = hotelRepository.count();
            stats.setTotalHotels(totalHotels);

            long totalRooms = roomRepository.count();
            stats.setTotalRooms(totalRooms);

            long availableRooms = roomRepository.countByAvailableTrue();
            stats.setAvailableRooms(availableRooms);

            // Топ 5 самых популярных комнат
            List<Room> popularRooms = roomRepository.findTop5ByOrderByTimesBookedDesc();
            stats.setMostPopularRooms(popularRooms.stream()
                    .map(room -> room.getNumber() + " (" + room.getTimesBooked() + " bookings)")
                    .collect(Collectors.toList()));
        }

        return stats;
    }
}