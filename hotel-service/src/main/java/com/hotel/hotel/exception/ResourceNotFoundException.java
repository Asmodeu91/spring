package com.hotel.hotel.exception;

/**
 * Exception thrown when a requested resource is not found.
 *
 * Args:
 *     message: Description of the error
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with specified message.
     *
     * Args:
     *     message: Error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new ResourceNotFoundException with message and cause.
     *
     * Args:
     *     message: Error message
     *     cause: Root cause of the exception
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
