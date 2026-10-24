package com.foodlink.quality_wastage_service.entity;

import jakarta.persistence.*;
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

    @Column(name = "inspection_id", nullable = false)
    private Long inspectionId;

    @Column(name = "inventory_id", nullable = false)
    private Long inventoryId;

    @Column(name = "quantity_wasted", nullable = false)
    private Double quantityWasted;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WastageReason reason;

    @Column(name = "wastage_date")
    private LocalDate wastageDate;

    @Column(name = "corrective_action")
    private String correctiveAction;

    @Column(name = "action_taken_by")
    private String actionTakenBy;
}