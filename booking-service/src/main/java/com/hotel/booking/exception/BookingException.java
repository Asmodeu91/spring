package com.hotel.booking.exception;

import lombok.Getter;

@Getter
public class BookingException extends RuntimeException {
    private final ErrorCode errorCode;

    public BookingException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BookingException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
