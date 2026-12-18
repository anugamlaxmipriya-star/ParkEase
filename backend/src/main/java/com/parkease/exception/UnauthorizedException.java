package com.parkease.exception;

/**
 * Thrown when authentication fails or credentials are missing/invalid (HTTP 401).
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
