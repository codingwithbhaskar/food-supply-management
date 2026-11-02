package com.foodlink.nutrition_programme_service.service;

import com.foodlink.nutrition_programme_service.entity.EnrollmentStatus;
import com.foodlink.nutrition_programme_service.exception.DuplicateResourceException;
import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import com.foodlink.nutrition_programme_service.entity.ProgrammeEnrollment;
import com.foodlink.nutrition_programme_service.entity.ProgrammeStatus;
import com.foodlink.nutrition_programme_service.repository.NutritionProgrammeRepository;
import com.foodlink.nutrition_programme_service.repository.ProgrammeEnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class ProgrammeEnrollmentService {

    @Autowired
    private ProgrammeEnrollmentRepository programmeEnrollmentRepository;

    @Autowired
    private NutritionProgrammeRepository nutritionProgrammeRepository;

    private static final Map<EnrollmentStatus, Set<EnrollmentStatus>> ALLOWED_TRANSITIONS = Map.of(
            EnrollmentStatus.ENROLLED, Set.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.WITHDRAWN),
            EnrollmentStatus.ACTIVE, Set.of(EnrollmentStatus.COMPLETED, EnrollmentStatus.WITHDRAWN),
            EnrollmentStatus.COMPLETED, Set.of(),
            EnrollmentStatus.WITHDRAWN, Set.of()
    );

    public List<ProgrammeEnrollment> getAllEnrollments() {
        return programmeEnrollmentRepository.findAll();
    }

    public Optional<ProgrammeEnrollment> getEnrollmentById(Long id) {
        return programmeEnrollmentRepository.findById(id);
    }

    public List<ProgrammeEnrollment> getByProgramme(Long programmeId) {
        return programmeEnrollmentRepository.findByProgrammeId(programmeId);
    }

    public List<ProgrammeEnrollment> getByBeneficiary(Long beneficiaryId) {
        return programmeEnrollmentRepository.findByBeneficiaryId(beneficiaryId);
    }

    public List<ProgrammeEnrollment> getByStatus(EnrollmentStatus status) {
        return programmeEnrollmentRepository.findByStatus(status);
    }

    public long countActiveInProgramme(Long programmeId) {
        return programmeEnrollmentRepository.countByProgrammeIdAndStatus(programmeId, EnrollmentStatus.ACTIVE);
    }

    public long countTotalInProgramme(Long programmeId) {
        return programmeEnrollmentRepository.countByProgrammeId(programmeId);
    }

    public ProgrammeEnrollment createEnrollment(ProgrammeEnrollment enrollment) {
        NutritionProgramme programme = nutritionProgrammeRepository
                .findById(enrollment.getProgrammeId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programme not found with ID: " + enrollment.getProgrammeId()));

        if (programme.getStatus() == ProgrammeStatus.COMPLETED
                || programme.getStatus() == ProgrammeStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Cannot enroll into a programme with status " + programme.getStatus());
        }

        // (programme_id, beneficiary_id) is UNIQUE; a repeat is a conflict with
        // existing data, so it answers 409 instead of the previous 400.
        if (programmeEnrollmentRepository.existsByProgrammeIdAndBeneficiaryId(
                enrollment.getProgrammeId(), enrollment.getBeneficiaryId())) {
            throw new DuplicateResourceException(
                    "Beneficiary " + enrollment.getBeneficiaryId()
                            + " is already enrolled in programme " + enrollment.getProgrammeId());
        }

        if (programme.getTargetBeneficiaryCount() != null) {
            long currentCount = programmeEnrollmentRepository.countByProgrammeId(enrollment.getProgrammeId());
            if (currentCount >= programme.getTargetBeneficiaryCount()) {
                throw new IllegalArgumentException(
                        "Programme has reached its capacity of " + programme.getTargetBeneficiaryCount()
                                + " beneficiaries");
            }
        }

        if (enrollment.getEnrollmentDate() == null) {
            enrollment.setEnrollmentDate(LocalDate.now());
        }
        if (enrollment.getStatus() == null) {
            enrollment.setStatus(EnrollmentStatus.ENROLLED);
        }
        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new IllegalArgumentException("New enrollments must start with status ENROLLED");
        }

        return programmeEnrollmentRepository.save(enrollment);
    }

    public ProgrammeEnrollment updateEnrollment(Long id, ProgrammeEnrollment updated) {
        return programmeEnrollmentRepository.findById(id).map(existing -> {
            if (existing.getStatus() == EnrollmentStatus.COMPLETED
                    || existing.getStatus() == EnrollmentStatus.WITHDRAWN) {
                throw new IllegalArgumentException(
                        "Cannot modify an enrollment with status " + existing.getStatus());
            }
            // This method only ever applied notes. Everything else in the body was
            // dropped in silence, so a caller moving an enrollment to another
            // programme got 200 and no change. Those fields are fixed after
            // creation, so an attempt to change one is now an error.
            rejectChange("programmeId", updated.getProgrammeId(), existing.getProgrammeId());
            rejectChange("beneficiaryId", updated.getBeneficiaryId(), existing.getBeneficiaryId());
            rejectChange("enrollmentDate", updated.getEnrollmentDate(), existing.getEnrollmentDate());
            rejectChange("exitDate", updated.getExitDate(), existing.getExitDate());
            rejectChange("status", updated.getStatus(), existing.getStatus());

            existing.setNotes(updated.getNotes());
            return programmeEnrollmentRepository.save(existing);
        }).orElse(null);
    }

    public ProgrammeEnrollment changeStatus(Long id, EnrollmentStatus newStatus) {
        return programmeEnrollmentRepository.findById(id).map(existing -> {
            EnrollmentStatus currentStatus = existing.getStatus();
            Set<EnrollmentStatus> allowed = ALLOWED_TRANSITIONS.get(currentStatus);

            if (allowed == null || !allowed.contains(newStatus)) {
                throw new IllegalArgumentException(
                        "Invalid status transition: " + currentStatus + " -> " + newStatus
                                + ". Allowed from " + currentStatus + ": "
                                + (allowed == null || allowed.isEmpty() ? "none (terminal state)" : allowed));
            }

            existing.setStatus(newStatus);

            if (newStatus == EnrollmentStatus.COMPLETED || newStatus == EnrollmentStatus.WITHDRAWN) {
                existing.setExitDate(LocalDate.now());
            }

            return programmeEnrollmentRepository.save(existing);
        }).orElse(null);
    }

    /**
     * Fields this update does not apply are rejected rather than silently
     * discarded. A client that sends the record back unchanged (the usual
     * GET-then-PUT round trip) passes, because only an attempted change
     * fails. Previously such a field was dropped without a word and the
     * caller got 200 with the old value still stored.
     */
    private static void rejectChange(String field, Object incoming, Object current) {
        if (incoming != null && !incoming.equals(current)) {
            String hint = "status".equals(field)
                    ? " Use PATCH /api/enrollments/{id}/status/{newStatus} to change it."
                    : "";
            throw new IllegalArgumentException(
                    "Field '" + field + "' cannot be changed through this update"
                            + " (current value: " + current + ")." + hint);
        }
    }

    public void deleteEnrollment(Long id) {
        programmeEnrollmentRepository.deleteById(id);
    }
}