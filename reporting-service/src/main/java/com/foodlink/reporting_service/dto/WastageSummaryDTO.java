package com.foodlink.reporting_service.dto;

import java.util.List;
import java.util.Map;

public record WastageSummaryDTO(
        ReportMetadata metadata,
        Double totalQuantityWasted,
        Double totalEstimatedLoss,
        Integer totalRecords,
        Map<String, ReasonBreakdown> breakdownByReason,
        String mostCommonReason,
        List<TopWastedItem> topWastedItems
) {

    public record ReasonBreakdown(
            Long recordCount,
            Double totalQuantity,
            Double totalLossValue,
            Double percentageOfTotal
    ) {}

    public record TopWastedItem(
            Long foodItemId,
            String foodItemName,
            Double quantityWasted,
            Double lossValue
    ) {}
}