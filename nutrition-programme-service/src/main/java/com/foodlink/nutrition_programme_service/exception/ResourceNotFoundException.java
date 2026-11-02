package com.foodlink.nutrition_programme_service.exception;

/**
 * Thrown when a request names a record that does not exist.
 *
 * GlobalExceptionHandler turns this into a 404 carrying the same JSON
 * shape as every other error in this service.
 *
 * Controllers previously returned ResponseEntity.notFound().build(),
 * which produces a 404 with an empty body and never reaches the
 * handler -- so a client received structured JSON for every error
 * except the most common one.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}