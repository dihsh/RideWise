package com.airtribe.ridewise.exception;

/**
 * Custom Exception thrown when no suitable or available driver is found for a ride request.
 */
public class NoDriverAvailableException extends RuntimeException {
    public NoDriverAvailableException(String message) {
        super(message);
    }
}
