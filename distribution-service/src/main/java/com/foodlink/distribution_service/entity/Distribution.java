package com.foodlink.distribution_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "distributions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Distribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Beneficiary ID is required")
    @Column(name = "beneficiary_id", nullable = false)
    private Long beneficiaryId;

    @NotNull(message = "Food item ID is required")
    @Column(name = "food_item_id", nullable = false)
    private Long foodItemId;

    @Column(name = "inventory_id")
    private Long inventoryId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    @Column(nullable = false)
    private Double quantity;

    @NotNull(message = "Planned date is required")
    @Column(name = "planned_date", nullable = false)
    private LocalDate plannedDate;

    @Column(name = "distribution_date")
    private LocalDate distributionDate;

    @NotBlank(message = "Distribution centre is required")
    @Column(name = "distribution_centre", nullable = false)
    private String distributionCentre;

    @Column(name = "distributed_by")
    private String distributedBy;

    @Column(name = "received_by")
    private String receivedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DistributionStatus status;

    private String remarks;
}