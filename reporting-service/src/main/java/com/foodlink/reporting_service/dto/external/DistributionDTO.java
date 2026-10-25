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
public class DistributionDTO {
    private Long id;
    private Long beneficiaryId;
    private Long foodItemId;
    private Double quantity;
    private LocalDate plannedDate;
    private LocalDate distributionDate;
    private String distributionCentre;
    private String status;
}