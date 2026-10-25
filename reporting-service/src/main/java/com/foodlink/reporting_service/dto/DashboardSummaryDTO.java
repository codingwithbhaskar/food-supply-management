package com.foodlink.reporting_service.dto;

/**
 * Aggregated system-wide snapshot.
 *
 * NULL CONVENTION: any field may be null when its source service was
 * unavailable. Null means "not fetched"; zero means "genuinely zero".
 * Check metadata.unavailableServices() to interpret nulls.
 */
public record DashboardSummaryDTO(
        ReportMetadata metadata,
        FoodItemStats foodItems,
        BeneficiaryStats beneficiaries,
        StockStats stock,
        DistributionStats distributions,
        ProcurementStats procurements,
        ProgrammeStats programmes,
        WastageStats wastage
) {

    public record FoodItemStats(Long total, Long active) {}

    public record BeneficiaryStats(Long total, Long active, Long eligible) {}

    public record StockStats(
            Long totalBatches,
            Long lowStockCount,
            Long expiredCount,
            Double totalQuantity
    ) {}

    public record DistributionStats(
            Long total,
            Long delivered,
            Long pending,
            Double totalQuantityDistributed
    ) {}

    public record ProcurementStats(
            Long total,
            Double totalCost,
            Long overdueCount
    ) {}

    public record ProgrammeStats(Long total, Long active) {}

    public record WastageStats(
            Double totalQuantityWasted,
            Double totalEstimatedLoss,
            Long recordCount
    ) {}
}