package com.foodlink.fooditemservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "food_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Food item name is required")
    @Column(nullable = false, unique = true)
    private String name;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FoodCategory category;

    @NotNull(message = "Unit of measure is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "unit_of_measure", nullable = false)
    private UnitOfMeasure unitOfMeasure;

    @PositiveOrZero(message = "Calories per unit cannot be negative")
    @Column(name = "calories_per_unit")
    private Double caloriesPerUnit;

    @PositiveOrZero(message = "Protein cannot be negative")
    @Column(name = "protein_grams")
    private Double proteinGrams;

    @PositiveOrZero(message = "Carbohydrates cannot be negative")
    @Column(name = "carbohydrates_grams")
    private Double carbohydratesGrams;

    @PositiveOrZero(message = "Fat cannot be negative")
    @Column(name = "fat_grams")
    private Double fatGrams;

    @Positive(message = "Recommended quantity must be greater than zero")
    @Column(name = "recommended_quantity")
    private Double recommendedQuantity;

    @Positive(message = "Shelf life must be greater than zero")
    @Column(name = "shelf_life_days")
    private Integer shelfLifeDays;

    @Column(name = "storage_instructions")
    private String storageInstructions;

    @Column(name = "is_active")
    private Boolean isActive = true;
}