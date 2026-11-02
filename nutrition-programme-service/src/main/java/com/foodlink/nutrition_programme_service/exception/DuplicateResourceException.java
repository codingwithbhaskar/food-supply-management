package com.foodlink.nutrition_programme_service.exception;

/**
 * Thrown when creating or renaming a record would collide with one that
 * already exists (a duplicate programme name, or a beneficiary enrolled
 * twice in the same programme).
 *
 * GlobalExceptionHandler maps this to 409 Conflict. These cases used to
 * throw IllegalArgumentException and answer 400, which told a client the
 * request was malformed when it was in fact a conflict with stored data.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
