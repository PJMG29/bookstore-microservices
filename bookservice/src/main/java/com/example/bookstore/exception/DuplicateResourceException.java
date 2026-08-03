package com.example.bookstore.exception;

/**
 * DuplicateResourceException.java - thrown when someone tries to create
 * something that violates a uniqueness rule (like an ISBN that already
 * exists). GlobalExceptionHandler turns this into a 409 Conflict response.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}

