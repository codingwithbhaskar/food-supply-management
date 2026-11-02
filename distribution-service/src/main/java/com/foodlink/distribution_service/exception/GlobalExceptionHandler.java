package com.foodlink.distribution_service.exception;

import com.foodlink.distribution_service.exception.InventoryUnavailableException;
import com.foodlink.distribution_service.exception.StockAdjustmentRejectedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("fieldErrors", fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Bad Request");
        response.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * A 404 with a body. Previously a missing record produced
     * ResponseEntity.notFound().build() inside the controller -- status
     * 404, Content-Length 0 -- while every other error here returned
     * JSON with error, message and timestamp. Clients had to special-case
     * the most common failure.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.NOT_FOUND.value());
        response.put("error", "Not Found");
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * A path or query value that cannot be converted: an unknown enum
     * constant, a non-numeric id, a malformed date. Spring raises this
     * before the controller runs.
     *
     * With no handler for it, Spring fell back to the exception's cause
     * (IllegalArgumentException / NumberFormatException) and the client saw
     * internals such as "No enum constant com.foodlink....StockStatus.JUNK".
     * This answers 400 and names the parameter and the accepted values.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Bad Request");
        response.put("message", "Invalid value '" + abbreviate(String.valueOf(ex.getValue()))
                + "' for parameter '" + ex.getName() + "': must be " + describe(ex.getRequiredType()));

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * A database constraint rejected the write -- a duplicate unique value or a
     * broken reference. The service layer checks the known cases first and
     * answers with a clear message; without this handler anything it missed
     * reached the client as a bare 500.
     *
     * The message stays generic on purpose: the driver's text names tables,
     * columns and constraints, which should not leave the service.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.CONFLICT.value());
        response.put("error", "Conflict");
        response.put("message", "The request conflicts with existing data or a database constraint");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * The stock movement was refused by inventory-service, so the status change
     * did not happen. 409 rather than 400: the request was well formed, it
     * conflicts with the state of the batch.
     */
    @ExceptionHandler(StockAdjustmentRejectedException.class)
    public ResponseEntity<Map<String, Object>> handleStockRejected(StockAdjustmentRejectedException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.CONFLICT.value());
        response.put("error", "Conflict");
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * inventory-service was unreachable, so stock could not be moved and the
     * distribution kept its previous status. Nothing was half-applied.
     */
    @ExceptionHandler(InventoryUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleInventoryUnavailable(InventoryUnavailableException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("error", "Service Unavailable");
        response.put("unavailableService", "inventory-service");
        response.put("message", "Stock could not be adjusted because inventory-service "
                + "could not be reached, so the status was left unchanged. Try again.");

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }

    private static String abbreviate(String value) {
        return value.length() <= 60 ? value : value.substring(0, 57) + "...";
    }

    private static String describe(Class<?> type) {
        if (type == null) {
            return "a valid value";
        }
        if (type.isEnum()) {
            return "one of " + Arrays.stream(type.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
        }
        if (LocalDate.class.equals(type)) {
            return "a date in yyyy-MM-dd format";
        }
        if (Number.class.isAssignableFrom(type) || type.isPrimitive()) {
            return "a valid number";
        }
        return "a valid " + type.getSimpleName();
    }
}
