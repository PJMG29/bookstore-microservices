package com.example.bookstore.exception;

/**
 * ResourceNotFoundException.java - thrown whenever we look something up
 * by id, and it doesn't exist. GlobalExceptionHandler catches this and
 * turns it into a 404 response automatically.
 *
 * Extending RuntimeException (not the checked Exception) means callers
 * don't have to wrap every method call in try/catch or declare
 * "throws" everywhere - it can bubble straight up to our exception
 * handler without any extra boilerplate.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

