package com.foodlink.nutrition_programme_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "programme_enrollments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"programme_id", "beneficiary_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgrammeEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Programme ID is required")
    @Column(name = "programme_id", nullable = false)
    private Long programmeId;

    @NotNull(message = "Beneficiary ID is required")
    @Column(name = "beneficiary_id", nullable = false)
    private Long beneficiaryId;

    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    @Column(name = "exit_date")
    private LocalDate exitDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status;

    private String notes;
}