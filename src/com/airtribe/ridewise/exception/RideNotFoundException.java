package com.airtribe.ridewise.exception;

/**
 * Custom Exception thrown when a requested Ride cannot be found in the repository.
 */
public class RideNotFoundException extends RuntimeException {
    public RideNotFoundException(String message) {
        super(message);
    }
}
