package com.foodlink.quality_wastage_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "quality_inspections")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QualityInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Inventory ID is required")
    @Column(name = "inventory_id", nullable = false)
    private Long inventoryId;

    @Column(name = "food_item_id")
    private Long foodItemId;

    @NotNull(message = "Inspection date is required")
    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;

    @NotBlank(message = "Inspector name is required")
    @Column(name = "inspected_by", nullable = false)
    private String inspectedBy;

    @PositiveOrZero(message = "Quantity inspected cannot be negative")
    @Column(name = "quantity_inspected")
    private Double quantityInspected;

    @NotNull(message = "Inspection result is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InspectionResult result;

    @Column(name = "wastage_recorded")
    private Boolean wastageRecorded = false;

    private String remarks;
}