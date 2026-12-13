package com.hackathon.creditcard.exception;

/**
 * Thrown when a customer attempts to submit a new application
 * while already having an approved application on file.
 */
public class DuplicateApplicationException extends RuntimeException {

    public DuplicateApplicationException(String message) {
        super(message);
    }
}
