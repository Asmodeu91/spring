package com.hotel.booking.controller;

import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.BookingStatisticsDTO;
import com.hotel.booking.service.BookingServiceInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Booking Controller для управления бронированиями.
 *
 * Предоставляет API для создания, фильтрации, просмотра и отмены бронирований.
 */
@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class BookingController {

    private final BookingServiceInterface bookingService;

    /**
     * Получить бронирование по ID (только владелец).
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingResponseDTO> getBooking(
            @RequestHeader(value = "X-Username", required = false) String username,
            @PathVariable Long id) {
        BookingResponseDTO dto = bookingService.getBooking(id, username);
        return ResponseEntity.ok(dto);
    }

    /**
     * Список своих бронирований (пагинация и фильтры).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Page<BookingResponseDTO>> getUserBookings(
            @RequestHeader(value = "X-Username", required = false) String username,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) Long hotelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<BookingResponseDTO> result = bookingService.getUserBookingsWithFilters(
                username, status, startDate, endDate, hotelId, pageable);
        return ResponseEntity.ok(result);
    }

    /**
     * Создать бронирование c поддержкой саги и идемпотентности (реализация в сервисе).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingResponseDTO> createBooking(
            @RequestHeader(value = "X-Username", required = false) String username,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody BookingRequestDTO request) {
        BookingResponseDTO created = bookingService.createBooking(request, username, idempotencyKey);
        HttpStatus status = "CONFIRMED".equalsIgnoreCase(created.getStatus()) ? HttpStatus.CREATED : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(created);
    }

    /**
     * Отменить бронирование (сага: компенсация).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingResponseDTO> cancelBooking(
            @RequestHeader(value = "X-Username", required = false) String username,
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        BookingResponseDTO cancelled = bookingService.cancelBooking(id, username, reason);
        return ResponseEntity.ok(cancelled);
    }

    /**
     * Статистика по пользователю.
     */
    @GetMapping("/me/stats")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingStatisticsDTO> myStats(
            @RequestHeader(value = "X-Username", required = false) String username) {
        return ResponseEntity.ok(bookingService.getUserBookingStatistics(username));
    }

    /**
     * Все бронирования (админ).
     */
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<BookingResponseDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(bookingService.getAllBookings(PageRequest.of(page, size)));
    }
}
