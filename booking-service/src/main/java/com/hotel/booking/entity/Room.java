package com.hotel.booking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Room entity for storing room information in Booking Service.
 *
 * This is a simplified representation of a room for booking purposes.
 * The authoritative room data is maintained in the Hotel Service.
 *
 * Args:
 *     id: Unique identifier
 *     hotelId: Reference to the hotel
 *     number: Room number
 *     type: Type of room
 *     price: Price per night
 *     capacity: Guest capacity
 *     timesBooked: Number of times this room has been booked
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {
    private Long id;
    private Long hotelId;
    private String number;
    private String type;
    private Double price;
    private Integer capacity;
    private Long timesBooked;
}
