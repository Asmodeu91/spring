package com.hotel.booking.exception;

public enum ErrorCode {
    BOOKING_NOT_FOUND("BOOKING_001", "Booking not found"),
    USER_NOT_FOUND("USER_001", "User not found"),
    ROOM_NOT_AVAILABLE("ROOM_001", "Room not available"),
    INVALID_BOOKING_DATES("BOOKING_002", "Invalid booking dates"),
    BOOKING_CONFLICT("BOOKING_003", "Booking conflict"),
    ACCESS_DENIED("AUTH_001", "Access denied"),
    INVALID_REQUEST("REQ_001", "Invalid request"),
    UNAUTHORIZED("AUTH_002", "Unauthorized"),
    INVALID_TOKEN("AUTH_003", "Invalid token"),
    INVALID_CREDENTIALS("AUTH_004", "Invalid username or password"),
    USER_INACTIVE("USER_002", "User account is inactive"),
    USER_ALREADY_EXISTS("USER_003", "User already exists"),
    BOOKING_FAILED("BOOKING_004", "Booking creation failed"),
    BOOKING_CANCELLATION_FAILED("BOOKING_005", "Booking cancellation failed"),
    BOOKING_NOT_CANCELLABLE("BOOKING_006", "Booking cannot be cancelled");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
