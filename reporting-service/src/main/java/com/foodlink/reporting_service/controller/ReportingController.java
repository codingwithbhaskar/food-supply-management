package com.foodlink.reporting_service.controller;

import com.foodlink.reporting_service.dto.*;
import com.foodlink.reporting_service.service.DashboardReportService;
import com.foodlink.reporting_service.service.DetailedReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final DashboardReportService dashboardReportService;
    private final DetailedReportService detailedReportService;

    public ReportingController(DashboardReportService dashboardReportService,
                               DetailedReportService detailedReportService) {
        this.dashboardReportService = dashboardReportService;
        this.detailedReportService = detailedReportService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryDTO> getDashboard() {
        return ResponseEntity.ok(dashboardReportService.getDashboardSummary());
    }

    @GetMapping("/stock-alerts")
    public ResponseEntity<List<StockAlertDTO>> getStockAlerts(
            @RequestParam(defaultValue = "30") int expiryWarningDays) {
        return ResponseEntity.ok(detailedReportService.getStockAlerts(expiryWarningDays));
    }

    @GetMapping("/wastage-summary")
    public ResponseEntity<WastageSummaryDTO> getWastageSummary() {
        return ResponseEntity.ok(detailedReportService.getWastageSummary());
    }

    @GetMapping("/beneficiary-report")
    public ResponseEntity<BeneficiaryReportDTO> getBeneficiaryReport() {
        return ResponseEntity.ok(detailedReportService.getBeneficiaryReport());
    }

    @GetMapping("/food-item-report")
    public ResponseEntity<FoodItemReportDTO> getFoodItemReport() {
        return ResponseEntity.ok(detailedReportService.getFoodItemReport());
    }
}