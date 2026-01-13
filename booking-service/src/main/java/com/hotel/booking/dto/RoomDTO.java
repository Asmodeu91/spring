package com.hotel.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Room entity returned by Hotel Service.
 *
 * This DTO mirrors Hotel Service RoomDTO to allow deserialization of
 * available/recommended rooms for auto-assignment and load balancing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomDTO {

    private Long id;
    private Long hotelId;
    private String number;
    private String type;
    private Double price;
    private Integer capacity;
    private String description;
    private Boolean available;
    private Long timesBooked;
    private Boolean isLocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}