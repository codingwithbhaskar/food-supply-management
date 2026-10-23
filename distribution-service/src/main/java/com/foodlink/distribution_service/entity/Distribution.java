package com.foodlink.distribution_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name="distributions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Distribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "beneficiary_id", nullable = false)
    private Long beneficiaryId;

    @Column(name="food_item_id",nullable = false)
    private Long foodItemId;

    @Column(nullable = false)
    private Double quantity;

    @Column(name="distribution_date",nullable = false)
    private LocalDate distributionDate;

    private String status;

}
