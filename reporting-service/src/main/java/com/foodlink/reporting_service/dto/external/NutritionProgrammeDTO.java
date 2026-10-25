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
public class NutritionProgrammeDTO {
    private Long id;
    private String programmeName;
    private String category;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer targetBeneficiaryCount;
    private Double dailyCaloriesPerBeneficiary;
    private String status;
}