package com.foodlink.fooditemservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="food_items")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class FoodItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String nutritionValue;

    private String unit;

    @Column(nullable = false)
    private Double recommendedQuantity ;
}
