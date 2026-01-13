package com.hotel.hotel.validation;

import com.hotel.hotel.dto.RoomDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Validator for room data.
 *
 * Validates room information before persistence to ensure data integrity
 * and business rule compliance.
 */
@Slf4j
@Component
public class RoomValidator {

    private static final int MIN_ROOM_NUMBER_LENGTH = 1;
    private static final int MAX_ROOM_NUMBER_LENGTH = 50;
    private static final int MIN_CAPACITY = 1;
    private static final int MAX_CAPACITY = 10;
    private static final double MIN_PRICE = 0.01;
    private static final double MAX_PRICE = 100000;

    /**
     * Validates room data.
     *
     * Args:
     *     roomDTO: Room data to validate
     *
     * Raises:
     *     IllegalArgumentException if validation fails
     */
    public void validateRoom(RoomDTO roomDTO) {
        if (roomDTO == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }

        validateRoomNumber(roomDTO.getNumber());
        validateRoomType(roomDTO.getType());
        validateCapacity(roomDTO.getCapacity());
        validatePrice(roomDTO.getPrice());
        validateHotelId(roomDTO.getHotelId());

        log.info("Room validation passed for room: {}", roomDTO.getNumber());
    }

    /**
     * Validates room number.
     *
     * Args:
     *     number: Room number to validate
     *
     * Raises:
     *     IllegalArgumentException if invalid
     */
    private void validateRoomNumber(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Room number cannot be empty");
        }

        if (number.length() < MIN_ROOM_NUMBER_LENGTH || number.length() > MAX_ROOM_NUMBER_LENGTH) {
            throw new IllegalArgumentException(
                    String.format("Room number length must be between %d and %d",
                            MIN_ROOM_NUMBER_LENGTH, MAX_ROOM_NUMBER_LENGTH));
        }
    }

    /**
     * Validates room type.
     *
     * Args:
     *     type: Room type to validate
     *
     * Raises:
     *     IllegalArgumentException if invalid
     */
    private void validateRoomType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Room type cannot be empty");
        }

        String[] validTypes = {"STANDARD", "DELUXE", "SUITE", "PRESIDENTIAL"};
        boolean isValid = false;
        for (String validType : validTypes) {
            if (validType.equals(type)) {
                isValid = true;
                break;
            }
        }

        if (!isValid) {
            throw new IllegalArgumentException(
                    "Room type must be one of: STANDARD, DELUXE, SUITE, PRESIDENTIAL");
        }
    }

    /**
     * Validates room capacity.
     *
     * Args:
     *     capacity: Guest capacity to validate
     *
     * Raises:
     *     IllegalArgumentException if invalid
     */
    private void validateCapacity(Integer capacity) {
        if (capacity == null) {
            throw new IllegalArgumentException("Room capacity cannot be null");
        }

        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException(
                    String.format("Room capacity must be between %d and %d",
                            MIN_CAPACITY, MAX_CAPACITY));
        }
    }

    /**
     * Validates room price.
     *
     * Args:
     *     price: Price per night to validate
     *
     * Raises:
     *     IllegalArgumentException if invalid
     */
    private void validatePrice(Double price) {
        if (price == null) {
            throw new IllegalArgumentException("Room price cannot be null");
        }

        if (price < MIN_PRICE || price > MAX_PRICE) {
            throw new IllegalArgumentException(
                    String.format("Room price must be between %.2f and %.2f",
                            MIN_PRICE, MAX_PRICE));
        }
    }

    /**
     * Validates hotel ID.
     *
     * Args:
     *     hotelId: Hotel ID to validate
     *
     * Raises:
     *     IllegalArgumentException if invalid
     */
    private void validateHotelId(Long hotelId) {
        if (hotelId == null || hotelId <= 0) {
            throw new IllegalArgumentException("Invalid hotel ID");
        }
    }
}
