package com.foodlink.nutrition_programme_service.controller;

import com.foodlink.nutrition_programme_service.entity.NutritionProgramme;
import com.foodlink.nutrition_programme_service.service.NutritionProgrammeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programmes")
public class NutritionProgrammeController {

    @Autowired
    private NutritionProgrammeService nutritionProgrammeService;

    @GetMapping
    public List<NutritionProgramme> getAllProgrammes() {
        return nutritionProgrammeService.getAllProgrammes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NutritionProgramme> getProgrammeById(@PathVariable Long id) {
        return nutritionProgrammeService.getProgrammeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<NutritionProgramme> createProgramme(@RequestBody NutritionProgramme programme) {
        NutritionProgramme saved = nutritionProgrammeService.createProgramme(programme);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NutritionProgramme> updateProgramme(@PathVariable Long id, @RequestBody NutritionProgramme programme) {
        NutritionProgramme updated = nutritionProgrammeService.updateProgramme(id, programme);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProgramme(@PathVariable Long id) {
        nutritionProgrammeService.deleteProgramme(id);
        return ResponseEntity.noContent().build();
    }
}