package com.foodlink.reporting_service.dto;

import java.util.Map;

public record BeneficiaryReportDTO(
        ReportMetadata metadata,
        Long totalBeneficiaries,
        Long activeBeneficiaries,
        Map<String, Long> countByCategory,
        Map<String, Long> countByEligibilityStatus,
        Map<String, Long> countByLocation,
        Double totalDailyCalorieDemand,
        Double averageCalorieRequirement
) {}