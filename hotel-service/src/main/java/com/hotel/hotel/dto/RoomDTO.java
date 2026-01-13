package com.hotel.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Room entity.
 *
 * This DTO is used for transferring room information between layers
 * and external services, including availability and booking statistics.
 *
 * Args:
 *     id: Unique identifier for the room
 *     hotelId: ID of the hotel this room belongs to
 *     number: Room number
 *     type: Type of room (STANDARD, DELUXE, SUITE, etc.)
 *     price: Price per night
 *     capacity: Maximum guest capacity
 *     description: Room description
 *     available: Whether room is available for booking
 *     timesBooked: Number of confirmed bookings
 *     isLocked: Whether room is temporarily locked
 *     createdAt: Creation timestamp
 *     updatedAt: Last update timestamp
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
