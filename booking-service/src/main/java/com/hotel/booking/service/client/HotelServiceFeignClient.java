package com.hotel.booking.service.client;

import com.hotel.booking.dto.AvailabilityRequestDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.dto.RoomDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Feign client for Hotel Service with resilience patterns.
 *
 * Implements:
 * - Circuit breaker pattern (failover if service down)
 * - Retry logic (automatic retry on transient failures)
 * - Timeout handling
 * - Graceful degradation
 */
@FeignClient(
        name = "hotel-service",
        url = "${hotel.service.url:http://localhost:8082}",
        fallback = HotelServiceFeignClientFallback.class
)
public interface HotelServiceFeignClient {

    /**
     * Get available rooms for hotel within date range.
     *
     * @param hotelId hotel identifier
     * @param startDate check-in date
     * @param endDate check-out date
     * @return list of available rooms
     */
    @GetMapping("/api/hotels/{hotelId}/available-rooms")
    @CircuitBreaker(name = "hotelService", fallbackMethod = "getAvailableRoomsFallback")
    @Retry(name = "hotelService")
    List<RoomDTO> getAvailableRooms(
            @PathVariable Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    );

    /**
     * Get recommended rooms (sorted by popularity).
     *
     * @param hotelId hotel identifier
     * @return list of recommended rooms sorted by times_booked
     */
    @GetMapping("/api/hotels/{hotelId}/recommended-rooms")
    @CircuitBreaker(name = "hotelService", fallbackMethod = "getRecommendedRoomsFallback")
    @Retry(name = "hotelService")
    List<RoomDTO> getRecommendedRooms(@PathVariable Long hotelId);

    /**
     * Confirm room availability (temporary hold).
     *
     * @param roomId room identifier
     * @param request availability request with correlation ID
     * @return availability status
     */
    @PostMapping("/internal/rooms/{roomId}/confirm-availability")
    @CircuitBreaker(name = "hotelService", fallbackMethod = "confirmAvailabilityFallback")
    @Retry(name = "hotelService")
    RoomAvailabilityDTO confirmAvailability(
            @PathVariable Long roomId,
            @RequestBody AvailabilityRequestDTO request
    );

    /**
     * Finalize booking (permanent confirmation at Hotel Service).
     *
     * @param roomId room identifier
     * @param correlationId booking correlation ID
     */
    @PostMapping("/internal/rooms/{roomId}/finalize")
    @CircuitBreaker(name = "hotelService", fallbackMethod = "finalizeBookingFallback")
    @Retry(name = "hotelService")
    void finalizeBooking(
            @PathVariable Long roomId,
            @RequestParam String correlationId
    );

    /**
     * Release room (compensation - undo temporary hold).
     *
     * @param roomId room identifier
     * @param correlationId booking correlation ID
     */
    @DeleteMapping("/internal/rooms/{roomId}/release")
    @CircuitBreaker(name = "hotelService", fallbackMethod = "releaseRoomFallback")
    @Retry(name = "hotelService")
    void releaseRoom(
            @PathVariable Long roomId,
            @RequestParam String correlationId
    );

    /**
     * Increment room popularity counter.
     *
     * @param roomId room identifier
     */
    @PostMapping("/internal/rooms/{roomId}/increment-times-booked")
    @CircuitBreaker(name = "hotelService", fallbackMethod = "incrementTimesBookedFallback")
    @Retry(name = "hotelService")
    void incrementTimesBooked(@PathVariable Long roomId);

    // Fallback methods for circuit breaker

    default List<RoomDTO> getAvailableRoomsFallback(Long hotelId, LocalDate startDate, LocalDate endDate, Exception e) {
        return Collections.emptyList();
    }

    default List<RoomDTO> getRecommendedRoomsFallback(Long hotelId, Exception e) {
        return Collections.emptyList();
    }

    default RoomAvailabilityDTO confirmAvailabilityFallback(Long roomId, AvailabilityRequestDTO request, Exception e) {
        return new RoomAvailabilityDTO(false, "Hotel service unavailable", null);
    }

    default void finalizeBookingFallback(Long roomId, String correlationId, Exception e) {
        throw new RuntimeException("Hotel service unavailable for finalization", e);
    }

    default void releaseRoomFallback(Long roomId, String correlationId, Exception e) {
        // Best effort - log and continue
    }

    default void incrementTimesBookedFallback(Long roomId, Exception e) {
        // Best effort - log and continue
    }
}