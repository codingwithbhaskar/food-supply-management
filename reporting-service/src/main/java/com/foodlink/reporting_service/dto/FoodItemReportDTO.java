package com.foodlink.reporting_service.dto;

import java.util.List;

public record FoodItemReportDTO(
        ReportMetadata metadata,
        List<FoodItemMetrics> items
) {

    public record FoodItemMetrics(
            Long foodItemId,
            String foodItemName,
            String category,
            Double stockAvailable,
            Double totalProcured,
            Double totalDistributed,
            Double totalWasted,
            Double wastagePercentage,
            Double utilisationPercentage
    ) {}
}