package com.hotel.hotel.validation;

import com.hotel.hotel.dto.HotelDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Validator for hotel data.
 *
 * Validates hotel information before persistence to ensure data integrity
 * and business rule compliance.
 */
@Slf4j
@Component
public class HotelValidator {

    /**
     * Validates hotel data.
     *
     * Args:
     *     hotelDTO: Hotel data to validate
     *
     * Raises:
     *     IllegalArgumentException if validation fails
     */
    public void validateHotel(HotelDTO hotelDTO) {
        if (hotelDTO == null) {
            throw new IllegalArgumentException("Hotel cannot be null");
        }

        if (hotelDTO.getName() == null || hotelDTO.getName().isBlank()) {
            throw new IllegalArgumentException("Hotel name cannot be empty");
        }

        if (hotelDTO.getName().length() < 2) {
            throw new IllegalArgumentException("Hotel name must be at least 2 characters long");
        }

        if (hotelDTO.getName().length() > 255) {
            throw new IllegalArgumentException("Hotel name cannot exceed 255 characters");
        }

        if (hotelDTO.getAddress() != null && hotelDTO.getAddress().length() > 500) {
            throw new IllegalArgumentException("Hotel address cannot exceed 500 characters");
        }

        if (hotelDTO.getRating() != null) {
            if (hotelDTO.getRating() < 0 || hotelDTO.getRating() > 5) {
                throw new IllegalArgumentException("Hotel rating must be between 0 and 5");
            }
        }

        log.info("Hotel validation passed for: {}", hotelDTO.getName());
    }
}
