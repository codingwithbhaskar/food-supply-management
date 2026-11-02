package com.foodlink.reporting_service.dto;

import java.util.List;

/**
 * Wrapper around the stock alert list.
 *
 * The endpoint used to return a bare List<StockAlertDTO>, which made an
 * empty response ambiguous: [] could mean "no alerts" or "inventory-service
 * was unreachable and we never looked". Every other report in this service
 * carries ReportMetadata for exactly that reason; this one now does too.
 *
 * NULL CONVENTION, as elsewhere in this service: alerts is null when the
 * data could not be fetched, and an empty list when there genuinely are no
 * alerts. Check metadata.unavailableServices() to tell them apart.
 */
public record StockAlertReportDTO(
        ReportMetadata metadata,
        List<StockAlertDTO> alerts
) {}
