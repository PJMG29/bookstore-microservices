package com.example.bookstore.exception;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * ErrorResponse.java - a consistent JSON shape for every error our API
 * ever returns, no matter what went wrong. This way, whoever's calling
 * our API (a frontend, Postman, another service) always knows exactly
 * what fields to expect in an error response.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    // Only populated for validation failures (e.g. "title": "Title is
    // required") - null/omitted for every other kind of error.
    private Map<String, String> validationErrors;
}

