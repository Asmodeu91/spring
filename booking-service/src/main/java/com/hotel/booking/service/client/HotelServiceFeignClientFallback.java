package com.hotel.booking.service.client;

import com.hotel.booking.dto.AvailabilityRequestDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.dto.RoomDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Fallback implementation for HotelServiceFeignClient.
 *
 * Provides graceful degradation when Hotel Service is unavailable.
 */
@Component
@Slf4j
public class HotelServiceFeignClientFallback implements HotelServiceFeignClient {

    @Override
    public List<RoomDTO> getAvailableRooms(Long hotelId, LocalDate startDate, LocalDate endDate) {
        log.warn("Hotel Service unavailable - returning empty available rooms list");
        return Collections.emptyList();
    }

    @Override
    public List<RoomDTO> getRecommendedRooms(Long hotelId) {
        log.warn("Hotel Service unavailable - returning empty recommended rooms list");
        return Collections.emptyList();
    }

    @Override
    public RoomAvailabilityDTO confirmAvailability(Long roomId, AvailabilityRequestDTO request) {
        log.warn("Hotel Service unavailable - cannot confirm availability for room {}", roomId);
        return new RoomAvailabilityDTO(false, "Hotel service unavailable", null);
    }

    @Override
    public void finalizeBooking(Long roomId, String correlationId) {
        log.error("Hotel Service unavailable - cannot finalize booking for room {} with correlationId {}",
                roomId, correlationId);
        throw new RuntimeException("Hotel service unavailable for finalization");
    }

    @Override
    public void releaseRoom(Long roomId, String correlationId) {
        log.warn("Hotel Service unavailable - cannot release room {} with correlationId {}",
                roomId, correlationId);
        // Best effort - do not throw exception
    }

    @Override
    public void incrementTimesBooked(Long roomId) {
        log.warn("Hotel Service unavailable - cannot increment times_booked for room {}", roomId);
        // Best effort - do not throw exception
    }
}