package com.foodlink.reporting_service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Metadata attached to every report produced by this service.
 *
 * @param generatedAt        when this report was computed
 * @param unavailableServices services that could not be reached; any metric
 *                            sourced from these will be null, not zero
 * @param complete           true when every source service responded successfully
 */
public record ReportMetadata(
        LocalDateTime generatedAt,
        List<String> unavailableServices,
        boolean complete
) {
    public static ReportMetadata of(List<String> unavailableServices) {
        return new ReportMetadata(
                LocalDateTime.now(),
                List.copyOf(unavailableServices),
                unavailableServices.isEmpty()
        );
    }
}