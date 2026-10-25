package com.foodlink.nutrition_programme_service.repository;

import com.foodlink.nutrition_programme_service.entity.EnrollmentStatus;
import com.foodlink.nutrition_programme_service.entity.ProgrammeEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProgrammeEnrollmentRepository extends JpaRepository<ProgrammeEnrollment, Long> {

    List<ProgrammeEnrollment> findByProgrammeId(Long programmeId);

    List<ProgrammeEnrollment> findByBeneficiaryId(Long beneficiaryId);

    List<ProgrammeEnrollment> findByStatus(EnrollmentStatus status);

    List<ProgrammeEnrollment> findByProgrammeIdAndStatus(Long programmeId, EnrollmentStatus status);

    boolean existsByProgrammeIdAndBeneficiaryId(Long programmeId, Long beneficiaryId);

    long countByProgrammeIdAndStatus(Long programmeId, EnrollmentStatus status);

    long countByProgrammeId(Long programmeId);
}