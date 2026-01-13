package com.hotel.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Data Transfer Object for room availability confirmation response.
 *
 * This DTO is returned when booking service confirms room availability
 * and represents the successful reservation of the room for the requested dates.
 *
 * Args:
 *     roomId: ID of the confirmed room
 *     isAvailable: Whether the room is available for the requested period
 *     startDate: Start date of the reservation
 *     endDate: End date of the reservation
 *     lockedUntil: Timestamp until which the room is locked
 *     message: Additional message about availability status
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomAvailabilityDTO {

    private Long roomId;
    private Boolean isAvailable;
    private LocalDate startDate;
    private LocalDate endDate;
    private String lockedUntil;
    private String message;
    private String correlationId;

    public RoomAvailabilityDTO(Boolean isAvailable, String message, String correlationId) {
        this.isAvailable = isAvailable;
        this.message = message;
        this.correlationId = correlationId;
    }

    public boolean isAvailable() {
        return isAvailable != null && isAvailable;
    }
}
