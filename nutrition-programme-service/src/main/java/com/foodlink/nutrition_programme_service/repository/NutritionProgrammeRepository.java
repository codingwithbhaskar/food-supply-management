package com.foodlink.nutrition_programme_service.repository;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import com.foodlink.nutrition_programme_service.entity.ProgrammeCategory;
import com.foodlink.nutrition_programme_service.entity.ProgrammeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NutritionProgrammeRepository extends JpaRepository<NutritionProgramme, Long> {

    List<NutritionProgramme> findByStatus(ProgrammeStatus status);

    List<NutritionProgramme> findByCategory(ProgrammeCategory category);

    boolean existsByProgrammeNameIgnoreCase(String programmeName);

    /** Same check as above but ignoring one row, so an update can keep its own name. */
    boolean existsByProgrammeNameIgnoreCaseAndIdNot(String programmeName, Long id);

    long countByStatus(ProgrammeStatus status);
}