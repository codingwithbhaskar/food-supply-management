package com.foodlink.nutrition_programme_service.repository;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NutritionProgrammeRepository extends JpaRepository<NutritionProgramme, Long> {
}