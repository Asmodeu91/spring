package com.hotel.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Hotel entity.
 *
 * This DTO is used for transferring hotel information between layers
 * and external services.
 *
 * Args:
 *     id: Unique identifier for the hotel
 *     name: Name of the hotel
 *     address: Physical address
 *     description: Hotel description
 *     city: City name
 *     country: Country name
 *     phoneNumber: Contact phone number
 *     email: Contact email
 *     rating: Hotel rating
 *     totalRooms: Total number of rooms
 *     availableRooms: Number of available rooms
 *     createdAt: Creation timestamp
 *     updatedAt: Last update timestamp
 *     isActive: Whether hotel is active
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelDTO {

    private Long id;
    private String name;
    private String address;
    private String description;
    private String city;
    private String country;
    private String phoneNumber;
    private String email;
    private Double rating;
    private Integer totalRooms;
    private Integer availableRooms;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isActive;
}
