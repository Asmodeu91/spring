package com.hotel.hotel.exception;

/**
 * Exception thrown when a room is not available for the requested period.
 *
 * Args:
 *     message: Description of the unavailability reason
 */
public class RoomNotAvailableException extends RuntimeException {

    /**
     * Constructs a new RoomNotAvailableException with specified message.
     *
     * Args:
     *     message: Error message
     */
    public RoomNotAvailableException(String message) {
        super(message);
    }

    /**
     * Constructs a new RoomNotAvailableException with message and cause.
     *
     * Args:
     *     message: Error message
     *     cause: Root cause of the exception
     */
    public RoomNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
