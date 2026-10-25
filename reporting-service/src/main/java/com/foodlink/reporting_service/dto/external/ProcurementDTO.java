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
public class ProcurementDTO {
    private Long id;
    private Long foodItemId;
    private String supplierName;
    private Double quantity;
    private Double unitPrice;
    private Double totalCost;
    private LocalDate orderDate;
    private LocalDate expectedDeliveryDate;
    private String status;
}