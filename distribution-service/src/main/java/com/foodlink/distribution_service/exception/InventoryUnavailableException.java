package com.foodlink.distribution_service.exception;

/**
 * inventory-service could not be reached, so stock was not adjusted.
 *
 * GlobalExceptionHandler maps this to 503 and the distribution keeps its
 * previous status. Failing the transition is the point: a dispatch that
 * cannot move stock would leave the status and the warehouse disagreeing.
 */
public class InventoryUnavailableException extends RuntimeException {

    public InventoryUnavailableException(Throwable cause) {
        super("inventory-service could not be reached", cause);
    }
}
