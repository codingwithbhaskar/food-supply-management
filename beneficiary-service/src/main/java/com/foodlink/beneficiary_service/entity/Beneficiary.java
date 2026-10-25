package com.foodlink.beneficiary_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "beneficiaries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age cannot be negative")
    @Max(value = 120, message = "Age must be realistic")
    @Column(nullable = false)
    private Integer age;

    @NotNull(message = "Gender is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be 10 digits")
    @Column(name = "contact_number")
    private String contactNumber;

    private String address;

    @NotBlank(message = "Location is required")
    @Column(nullable = false)
    private String location;

    @Min(value = 1, message = "Family size must be at least 1")
    @Column(name = "family_size")
    private Integer familySize;

    @Enumerated(EnumType.STRING)
    @Column(name = "income_group")
    private IncomeGroup incomeGroup;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryCategory category;

    @PositiveOrZero(message = "Daily calorie requirement cannot be negative")
    @Column(name = "daily_calorie_requirement")
    private Double dailyCalorieRequirement;

    @Column(name = "dietary_restrictions")
    private String dietaryRestrictions;

    @Enumerated(EnumType.STRING)
    @Column(name = "eligibility_status", nullable = false)
    private EligibilityStatus eligibilityStatus;

    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Column(name = "is_active")
    private Boolean isActive = true;
}