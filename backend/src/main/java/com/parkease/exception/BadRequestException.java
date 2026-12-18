package com.parkease.exception;

/**
 * Thrown when client input or business preconditions are invalid (HTTP 400).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
