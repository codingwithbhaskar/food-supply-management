package com.foodlink.distribution_service.exception;

/**
 * inventory-service refused the stock movement -- not enough stock in the
 * batch, the batch is quarantined or expired, or the batch does not exist.
 *
 * GlobalExceptionHandler maps this to 409 and passes inventory-service's own
 * message through, so the caller is told which of those it was.
 */
public class StockAdjustmentRejectedException extends RuntimeException {

    public StockAdjustmentRejectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
