package com.hotel.booking.service;

import com.hotel.booking.dto.AvailabilityRequestDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.dto.RoomDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * HTTP client for Hotel Service communication.
 *
 * Handles inter-service communication with resilience patterns
 * including circuit breaker and retry mechanisms.
 */
@Service
public class HotelServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(HotelServiceClient.class);

    @Value("${hotel-service.url:http://localhost:8081}")
    private String hotelServiceUrl;

    private final RestTemplate restTemplate;

    public HotelServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Confirms room availability with Hotel Service.
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "confirmAvailabilityFallback")
    @Retry(name = "hotelService")
    public RoomAvailabilityDTO confirmAvailability(Long roomId, AvailabilityRequestDTO request) {
        logger.info("Confirming availability for room: {} with correlationId: {}",
                roomId, request.getCorrelationId());

        String url = hotelServiceUrl + "/internal/rooms/" + roomId + "/confirm-availability";
        RoomAvailabilityDTO response = restTemplate.postForObject(url, request, RoomAvailabilityDTO.class);

        logger.info("Availability response for room {}: available={}", roomId, response != null && response.isAvailable());
        return response;
    }

    /**
     * Finalize booking at Hotel Service (mark BookingRecord CONFIRMED).
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "finalizeBookingFallback")
    @Retry(name = "hotelService")
    public void finalizeBooking(Long roomId, String correlationId) {
        logger.info("Finalizing booking at hotel for room: {} correlationId: {}", roomId, correlationId);
        String url = hotelServiceUrl + "/internal/rooms/" + roomId + "/finalize?correlationId=" + correlationId;
        restTemplate.postForObject(url, null, Void.class);
        logger.info("Finalize request sent for room: {} correlationId: {}", roomId, correlationId);
    }

    /**
     * Releases a room lock (compensation action).
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "releaseRoomFallback")
    @Retry(name = "hotelService")
    public void releaseRoom(Long roomId, String correlationId) {
        logger.info("Releasing room: {} with correlationId: {}", roomId, correlationId);

        String url = hotelServiceUrl + "/internal/rooms/" + roomId + "/release?correlationId=" + correlationId;
        restTemplate.postForObject(url, null, Void.class);

        logger.info("Room released: {}", roomId);
    }

    /**
     * Increments the times_booked counter for a room.
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "incrementTimesBookedFallback")
    @Retry(name = "hotelService")
    public void incrementTimesBooked(Long roomId) {
        logger.info("Incrementing times_booked for room: {}", roomId);

        String url = hotelServiceUrl + "/internal/rooms/" + roomId + "/increment-times-booked";
        restTemplate.postForObject(url, null, Void.class);

        logger.info("Times booked incremented for room: {}", roomId);
    }

    /**
     * Get available rooms for a hotel in a date range.
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "getAvailableRoomsFallback")
    @Retry(name = "hotelService")
    public List<RoomDTO> getAvailableRooms(Long hotelId, LocalDate startDate, LocalDate endDate) {
        logger.info("Fetching available rooms for hotel {} from {} to {}", hotelId, startDate, endDate);
        String url = String.format("%s/api/rooms/available?hotelId=%d&startDate=%s&endDate=%s",
                hotelServiceUrl, hotelId, startDate, endDate);
        ResponseEntity<RoomDTO[]> resp = restTemplate.getForEntity(url, RoomDTO[].class);
        RoomDTO[] body = resp.getBody();
        return body == null ? List.of() : Arrays.asList(body);
    }

    /**
     * Get recommended rooms (sorted by times_booked ascending) optionally filtered by hotel.
     */
    @CircuitBreaker(name = "hotelService", fallbackMethod = "getRecommendedRoomsFallback")
    @Retry(name = "hotelService")
    public List<RoomDTO> getRecommendedRooms(Long hotelId) {
        logger.info("Fetching recommended rooms for hotel {}", hotelId);
        String url = hotelServiceUrl + "/api/rooms/recommend";
        if (hotelId != null) {
            url += "?hotelId=" + hotelId;
        }
        ResponseEntity<RoomDTO[]> resp = restTemplate.getForEntity(url, RoomDTO[].class);
        RoomDTO[] body = resp.getBody();
        return body == null ? List.of() : Arrays.asList(body);
    }

    /**
     * Fallback methods
     */
    public RoomAvailabilityDTO confirmAvailabilityFallback(Long roomId, AvailabilityRequestDTO request, Exception e) {
        logger.error("Circuit breaker fallback: confirmAvailability for room: {}", roomId, e);
        throw new RuntimeException("Hotel Service is unavailable", e);
    }

    public void releaseRoomFallback(Long roomId, String correlationId, Exception e) {
        logger.error("Circuit breaker fallback: releaseRoom for room: {}", roomId, e);
        throw new RuntimeException("Hotel Service is unavailable", e);
    }

    public void incrementTimesBookedFallback(Long roomId, Exception e) {
        logger.error("Circuit breaker fallback: incrementTimesBooked for room: {}", roomId, e);
        throw new RuntimeException("Hotel Service is unavailable", e);
    }

    public List<RoomDTO> getAvailableRoomsFallback(Long hotelId, LocalDate startDate, LocalDate endDate, Exception e) {
        logger.error("Circuit breaker fallback: getAvailableRooms for hotel: {}", hotelId, e);
        throw new RuntimeException("Hotel Service is unavailable", e);
    }

    public List<RoomDTO> getRecommendedRoomsFallback(Long hotelId, Exception e) {
        logger.error("Circuit breaker fallback: getRecommendedRooms for hotel: {}", hotelId, e);
        throw new RuntimeException("Hotel Service is unavailable", e);
    }

    public void finalizeBookingFallback(Long roomId, String correlationId, Exception e) {
        logger.error("Circuit breaker fallback: finalizeBooking for room: {} correlationId: {}", roomId, correlationId, e);
        throw new RuntimeException("Hotel Service is unavailable", e);
    }
}
