package com.parkease.exception;

/**
 * Thrown when an operation conflicts with existing state, such as overlapping bookings or duplicate records (HTTP 409).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
