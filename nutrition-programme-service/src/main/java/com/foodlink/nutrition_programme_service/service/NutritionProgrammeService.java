package com.foodlink.nutrition_programme_service.service;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import com.foodlink.nutrition_programme_service.exception.DuplicateResourceException;
import com.foodlink.nutrition_programme_service.entity.ProgrammeCategory;
import com.foodlink.nutrition_programme_service.entity.ProgrammeStatus;
import com.foodlink.nutrition_programme_service.repository.NutritionProgrammeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class NutritionProgrammeService {

    @Autowired
    private NutritionProgrammeRepository nutritionProgrammeRepository;

    private static final Map<ProgrammeStatus, Set<ProgrammeStatus>> ALLOWED_TRANSITIONS = Map.of(
            ProgrammeStatus.PLANNED, Set.of(ProgrammeStatus.ACTIVE, ProgrammeStatus.CANCELLED),
            ProgrammeStatus.ACTIVE, Set.of(ProgrammeStatus.COMPLETED, ProgrammeStatus.CANCELLED),
            ProgrammeStatus.COMPLETED, Set.of(),
            ProgrammeStatus.CANCELLED, Set.of()
    );

    public List<NutritionProgramme> getAllProgrammes() {
        return nutritionProgrammeRepository.findAll();
    }

    public Optional<NutritionProgramme> getProgrammeById(Long id) {
        return nutritionProgrammeRepository.findById(id);
    }

    public List<NutritionProgramme> getByStatus(ProgrammeStatus status) {
        return nutritionProgrammeRepository.findByStatus(status);
    }

    public List<NutritionProgramme> getByCategory(ProgrammeCategory category) {
        return nutritionProgrammeRepository.findByCategory(category);
    }

    public long countByStatus(ProgrammeStatus status) {
        return nutritionProgrammeRepository.countByStatus(status);
    }

    public NutritionProgramme createProgramme(NutritionProgramme programme) {
        // A repeated name is a conflict with existing data, not a malformed
        // request, so it answers 409 like the other services do. It used to
        // throw IllegalArgumentException and come back as 400.
        if (nutritionProgrammeRepository.existsByProgrammeNameIgnoreCase(programme.getProgrammeName())) {
            throw new DuplicateResourceException(
                    "Programme already exists with name: " + programme.getProgrammeName());
        }
        if (programme.getStatus() == null) {
            programme.setStatus(ProgrammeStatus.PLANNED);
        }
        if (programme.getStatus() != ProgrammeStatus.PLANNED) {
            throw new IllegalArgumentException("New programmes must start with status PLANNED");
        }
        if (programme.getEndDate() != null
                && programme.getEndDate().isBefore(programme.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before the start date");
        }
        return nutritionProgrammeRepository.save(programme);
    }

    public NutritionProgramme updateProgramme(Long id, NutritionProgramme updated) {
        return nutritionProgrammeRepository.findById(id).map(existing -> {
            if (existing.getStatus() == ProgrammeStatus.COMPLETED
                    || existing.getStatus() == ProgrammeStatus.CANCELLED) {
                throw new IllegalArgumentException(
                        "Cannot modify a programme with status " + existing.getStatus());
            }
            rejectChange("status", updated.getStatus(), existing.getStatus());

            // programme_name is UNIQUE and only createProgramme checked it, so a
            // rename onto an existing name surfaced as an unhandled constraint
            // violation (500). The two date rules below are enforced on create and
            // were skipped here, letting an update store what a create would reject.
            if (nutritionProgrammeRepository.existsByProgrammeNameIgnoreCaseAndIdNot(
                    updated.getProgrammeName(), id)) {
                throw new DuplicateResourceException(
                        "Programme already exists with name: " + updated.getProgrammeName());
            }
            if (updated.getEndDate() != null
                    && updated.getEndDate().isBefore(updated.getStartDate())) {
                throw new IllegalArgumentException("End date cannot be before the start date");
            }

            existing.setProgrammeName(updated.getProgrammeName());
            existing.setDescription(updated.getDescription());
            existing.setCategory(updated.getCategory());
            existing.setMealPlanDescription(updated.getMealPlanDescription());
            existing.setDietaryRequirements(updated.getDietaryRequirements());
            existing.setStartDate(updated.getStartDate());
            existing.setEndDate(updated.getEndDate());
            existing.setTargetBeneficiaryCount(updated.getTargetBeneficiaryCount());
            existing.setDailyCaloriesPerBeneficiary(updated.getDailyCaloriesPerBeneficiary());
            existing.setCoordinatorName(updated.getCoordinatorName());
            return nutritionProgrammeRepository.save(existing);
        }).orElse(null);
    }

    public NutritionProgramme changeStatus(Long id, ProgrammeStatus newStatus) {
        return nutritionProgrammeRepository.findById(id).map(existing -> {
            ProgrammeStatus currentStatus = existing.getStatus();
            Set<ProgrammeStatus> allowed = ALLOWED_TRANSITIONS.get(currentStatus);

            if (allowed == null || !allowed.contains(newStatus)) {
                throw new IllegalArgumentException(
                        "Invalid status transition: " + currentStatus + " -> " + newStatus
                                + ". Allowed from " + currentStatus + ": "
                                + (allowed == null || allowed.isEmpty() ? "none (terminal state)" : allowed));
            }

            existing.setStatus(newStatus);
            return nutritionProgrammeRepository.save(existing);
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
                    ? " Use PATCH /api/programmes/{id}/status/{newStatus} to change it."
                    : "";
            throw new IllegalArgumentException(
                    "Field '" + field + "' cannot be changed through this update"
                            + " (current value: " + current + ")." + hint);
        }
    }

    public void deleteProgramme(Long id) {
        nutritionProgrammeRepository.deleteById(id);
    }
}