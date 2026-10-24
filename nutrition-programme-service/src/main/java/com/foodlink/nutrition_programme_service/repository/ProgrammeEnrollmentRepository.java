package com.foodlink.nutrition_programme_service.repository;

import com.foodlink.nutrition_programme_service.entity.ProgrammeEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgrammeEnrollmentRepository extends JpaRepository<ProgrammeEnrollment, Long> {
}