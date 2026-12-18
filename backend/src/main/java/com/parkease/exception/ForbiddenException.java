package com.parkease.exception;

/**
 * Thrown when an authenticated user lacks permission to access or modify a resource (HTTP 403).
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
