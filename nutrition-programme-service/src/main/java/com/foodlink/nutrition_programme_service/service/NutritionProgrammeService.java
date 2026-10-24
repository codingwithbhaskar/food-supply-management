package com.foodlink.nutrition_programme_service.service;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import com.foodlink.nutrition_programme_service.repository.NutritionProgrammeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NutritionProgrammeService {

    @Autowired
    private NutritionProgrammeRepository nutritionProgrammeRepository;

    public List<NutritionProgramme> getAllProgrammes() {
        return nutritionProgrammeRepository.findAll();
    }

    public Optional<NutritionProgramme> getProgrammeById(Long id) {
        return nutritionProgrammeRepository.findById(id);
    }

    public NutritionProgramme createProgramme(NutritionProgramme programme) {
        return nutritionProgrammeRepository.save(programme);
    }

    public NutritionProgramme updateProgramme(Long id, NutritionProgramme updatedProgramme) {
        return nutritionProgrammeRepository.findById(id).map(existing -> {
            existing.setProgrammeName(updatedProgramme.getProgrammeName());
            existing.setDescription(updatedProgramme.getDescription());
            existing.setCategory(updatedProgramme.getCategory());
            existing.setMealPlanDescription(updatedProgramme.getMealPlanDescription());
            existing.setDietaryRequirements(updatedProgramme.getDietaryRequirements());
            existing.setStartDate(updatedProgramme.getStartDate());
            existing.setEndDate(updatedProgramme.getEndDate());
            existing.setTargetBeneficiaryCount(updatedProgramme.getTargetBeneficiaryCount());
            existing.setStatus(updatedProgramme.getStatus());
            existing.setCoordinatorName(updatedProgramme.getCoordinatorName());
            return nutritionProgrammeRepository.save(existing);
        }).orElse(null);
    }

    public void deleteProgramme(Long id) {
        nutritionProgrammeRepository.deleteById(id);
    }
}