package com.foodlink.reporting_service.dto;

import java.time.LocalDate;

public record StockAlertDTO(
        Long inventoryId,
        Long foodItemId,
        String foodItemName,
        String batchNumber,
        Double currentQuantity,
        Double minStockLevel,
        LocalDate expiryDate,
        Long daysUntilExpiry,
        AlertType alertType,
        Severity severity
) {

    public enum AlertType {
        LOW_STOCK,
        EXPIRING_SOON,
        EXPIRED,
        DEPLETED
    }

    public enum Severity {
        INFO,
        WARNING,
        CRITICAL
    }
}