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
public class InventoryDTO {
    private Long id;
    private Long foodItemId;
    private String batchNumber;
    private Double quantity;
    private Double minStockLevel;
    private LocalDate expiryDate;
    private String status;
}