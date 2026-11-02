package com.foodlink.nutrition_programme_service.controller;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import com.foodlink.nutrition_programme_service.entity.ProgrammeCategory;
import com.foodlink.nutrition_programme_service.entity.ProgrammeStatus;
import com.foodlink.nutrition_programme_service.exception.ResourceNotFoundException;
import com.foodlink.nutrition_programme_service.service.NutritionProgrammeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/programmes")
public class NutritionProgrammeController {

    private static final String NOT_FOUND = "Programme not found with id: ";

    @Autowired
    private NutritionProgrammeService nutritionProgrammeService;

    @GetMapping
    public ResponseEntity<List<NutritionProgramme>> getAllProgrammes() {
        return ResponseEntity.ok(nutritionProgrammeService.getAllProgrammes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NutritionProgramme> getProgrammeById(@PathVariable Long id) {
        return nutritionProgrammeService.getProgrammeById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<NutritionProgramme>> getByStatus(@PathVariable ProgrammeStatus status) {
        return ResponseEntity.ok(nutritionProgrammeService.getByStatus(status));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<NutritionProgramme>> getByCategory(@PathVariable ProgrammeCategory category) {
        return ResponseEntity.ok(nutritionProgrammeService.getByCategory(category));
    }

    @GetMapping("/count/status/{status}")
    public ResponseEntity<Map<String, Object>> countByStatus(@PathVariable ProgrammeStatus status) {
        return ResponseEntity.ok(Map.of("status", status, "count", nutritionProgrammeService.countByStatus(status)));
    }

    @PostMapping
    public ResponseEntity<NutritionProgramme> createProgramme(@Valid @RequestBody NutritionProgramme programme) {
        return ResponseEntity.status(HttpStatus.CREATED).body(nutritionProgrammeService.createProgramme(programme));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NutritionProgramme> updateProgramme(@PathVariable Long id, @Valid @RequestBody NutritionProgramme programme) {
        NutritionProgramme updated = nutritionProgrammeService.updateProgramme(id, programme);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status/{newStatus}")
    public ResponseEntity<NutritionProgramme> changeStatus(@PathVariable Long id, @PathVariable ProgrammeStatus newStatus) {
        NutritionProgramme updated = nutritionProgrammeService.changeStatus(id, newStatus);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProgramme(@PathVariable Long id) {
        nutritionProgrammeService.deleteProgramme(id);
        return ResponseEntity.noContent().build();
    }
}