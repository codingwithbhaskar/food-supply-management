package com.foodlink.reporting_service.controller;

import com.foodlink.reporting_service.dto.*;
import com.foodlink.reporting_service.service.DashboardReportService;
import com.foodlink.reporting_service.service.DetailedReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    /**
     * Returns StockAlertReportDTO rather than a bare list, so the response
     * carries metadata like every other report here. A bare [] could not
     * say whether there were no alerts or no answer.
     */
    @GetMapping("/stock-alerts")
    public ResponseEntity<StockAlertReportDTO> getStockAlerts(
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
