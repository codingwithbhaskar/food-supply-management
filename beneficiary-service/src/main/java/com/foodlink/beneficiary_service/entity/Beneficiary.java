package com.foodlink.beneficiary_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "beneficiaries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer age;

    private String gender;

    @Column(name = "contact_number")
    private String contactNumber;

    private String location;

    @Column(name = "family_size")
    private Integer familySize;

    @Column(name = "income_group")
    private String incomeGroup;

    private String category;

    @Column(name = "nutritional_requirement")
    private String nutritionalRequirement;

    @Column(name = "is_eligible")
    private Boolean isEligible;
}