package com.foodlink.quality_wastage_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "wastage_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WastageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Inspection ID is required")
    @Column(name = "inspection_id", nullable = false)
    private Long inspectionId;

    @NotNull(message = "Inventory ID is required")
    @Column(name = "inventory_id", nullable = false)
    private Long inventoryId;

    @Column(name = "food_item_id")
    private Long foodItemId;

    @NotNull(message = "Quantity wasted is required")
    @Positive(message = "Quantity wasted must be greater than zero")
    @Column(name = "quantity_wasted", nullable = false)
    private Double quantityWasted;

    @PositiveOrZero(message = "Estimated loss value cannot be negative")
    @Column(name = "estimated_loss_value")
    private Double estimatedLossValue;

    @NotNull(message = "Wastage reason is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WastageReason reason;

    @NotNull(message = "Wastage date is required")
    @Column(name = "wastage_date", nullable = false)
    private LocalDate wastageDate;

    @NotBlank(message = "Corrective action is required")
    @Column(name = "corrective_action", nullable = false)
    private String correctiveAction;

    @NotBlank(message = "Action taken by is required")
    @Column(name = "action_taken_by", nullable = false)
    private String actionTakenBy;
}