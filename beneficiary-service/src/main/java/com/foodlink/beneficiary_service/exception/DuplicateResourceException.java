package com.foodlink.beneficiary_service.exception;

/**
 * Thrown when creating a record that already exists (same natural key).
 *
 * GlobalExceptionHandler maps this to 409 Conflict. It used to be an
 * IllegalArgumentException, and the handler mapped every
 * IllegalArgumentException to 409 -- so an unknown enum value in a URL
 * (a plain bad argument) was also reported as a "conflict".
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
