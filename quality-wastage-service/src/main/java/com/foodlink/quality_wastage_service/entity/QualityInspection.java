package com.foodlink.quality_wastage_service.entity;

import jakarta.persistence.*;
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

    @Column(name = "inventory_id", nullable = false)
    private Long inventoryId;

    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;

    @Column(name = "inspected_by")
    private String inspectedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InspectionResult result;

    private String remarks;
}