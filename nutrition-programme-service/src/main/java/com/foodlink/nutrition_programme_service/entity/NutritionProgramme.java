package com.foodlink.nutrition_programme_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "nutrition_programmes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NutritionProgramme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Programme name is required")
    @Column(name = "programme_name", nullable = false, unique = true)
    private String programmeName;

    private String description;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgrammeCategory category;

    @Column(name = "meal_plan_description")
    private String mealPlanDescription;

    @Column(name = "dietary_requirements")
    private String dietaryRequirements;

    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Positive(message = "Target beneficiary count must be greater than zero")
    @Column(name = "target_beneficiary_count")
    private Integer targetBeneficiaryCount;

    @PositiveOrZero(message = "Daily calories per beneficiary cannot be negative")
    @Column(name = "daily_calories_per_beneficiary")
    private Double dailyCaloriesPerBeneficiary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgrammeStatus status;

    @NotBlank(message = "Coordinator name is required")
    @Column(name = "coordinator_name", nullable = false)
    private String coordinatorName;
}