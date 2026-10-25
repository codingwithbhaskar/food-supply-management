package com.foodlink.reporting_service.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryDTO {
    private Long id;
    private String name;
    private Integer age;
    private String category;
    private String location;
    private String eligibilityStatus;
    private Double dailyCalorieRequirement;
    private Boolean isActive;
}