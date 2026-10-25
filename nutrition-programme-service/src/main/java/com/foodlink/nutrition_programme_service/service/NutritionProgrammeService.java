package com.foodlink.nutrition_programme_service.service;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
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
        if (nutritionProgrammeRepository.existsByProgrammeNameIgnoreCase(programme.getProgrammeName())) {
            throw new IllegalArgumentException(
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

    public void deleteProgramme(Long id) {
        nutritionProgrammeRepository.deleteById(id);
    }
}