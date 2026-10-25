package com.foodlink.reporting_service.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WastageRecordDTO {
    private Long id;
    private Long inspectionId;
    private Long foodItemId;
    private Double quantityWasted;
    private Double estimatedLossValue;
    private String reason;
    private LocalDate wastageDate;
}