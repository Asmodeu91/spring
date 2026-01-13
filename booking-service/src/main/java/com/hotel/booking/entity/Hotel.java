package com.hotel.booking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Hotel entity for caching hotel information in Booking Service.
 *
 * This is a simplified representation of hotel data cached from Hotel Service.
 * The authoritative hotel data is maintained in the Hotel Service.
 *
 * Args:
 *     id: Unique identifier
 *     name: Hotel name
 *     city: City name
 *     country: Country name
 *     rating: Hotel rating (0-5)
 *     description: Hotel description
 *     phoneNumber: Contact phone number
 *     email: Contact email
 *     totalRooms: Total number of rooms
 *     availableRooms: Number of available rooms
 *     isActive: Whether hotel is active
 *     lastSyncedAt: Last synchronization time with Hotel Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {
    private Long id;
    private String name;
    private String city;
    private String country;
    private Double rating;
    private String description;
    private String phoneNumber;
    private String email;
    private Integer totalRooms;
    private Integer availableRooms;
    private Boolean isActive = true;
    private LocalDateTime lastSyncedAt;
}