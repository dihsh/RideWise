package com.airtribe.ridewise.exception;

/**
 * Custom Exception thrown when invalid input arguments are supplied to services or menu.
 */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
