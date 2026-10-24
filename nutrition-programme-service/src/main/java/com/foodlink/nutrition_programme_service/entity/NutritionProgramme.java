package com.foodlink.nutrition_programme_service.entity;

import jakarta.persistence.*;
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

    @Column(name = "programme_name", nullable = false)
    private String programmeName;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgrammeCategory category;

    @Column(name = "meal_plan_description")
    private String mealPlanDescription;

    @Column(name = "dietary_requirements")
    private String dietaryRequirements;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "target_beneficiary_count")
    private Integer targetBeneficiaryCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgrammeStatus status;

    @Column(name = "coordinator_name")
    private String coordinatorName;
}