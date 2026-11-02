package com.foodlink.quality_wastage_service.controller;

import com.foodlink.quality_wastage_service.entity.InspectionResult;
import com.foodlink.quality_wastage_service.entity.QualityInspection;
import com.foodlink.quality_wastage_service.exception.ResourceNotFoundException;
import com.foodlink.quality_wastage_service.service.QualityInspectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inspections")
public class QualityInspectionController {

    private static final String NOT_FOUND = "Inspection not found with id: ";

    @Autowired
    private QualityInspectionService qualityInspectionService;

    @GetMapping
    public ResponseEntity<List<QualityInspection>> getAllInspections() {
        return ResponseEntity.ok(qualityInspectionService.getAllInspections());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QualityInspection> getInspectionById(@PathVariable Long id) {
        return qualityInspectionService.getInspectionById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/result/{result}")
    public ResponseEntity<List<QualityInspection>> getByResult(@PathVariable InspectionResult result) {
        return ResponseEntity.ok(qualityInspectionService.getByResult(result));
    }

    @GetMapping("/inventory/{inventoryId}")
    public ResponseEntity<List<QualityInspection>> getByInventory(@PathVariable Long inventoryId) {
        return ResponseEntity.ok(qualityInspectionService.getByInventory(inventoryId));
    }

    @GetMapping("/food-item/{foodItemId}")
    public ResponseEntity<List<QualityInspection>> getByFoodItem(@PathVariable Long foodItemId) {
        return ResponseEntity.ok(qualityInspectionService.getByFoodItem(foodItemId));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<QualityInspection>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(qualityInspectionService.getByDateRange(startDate, endDate));
    }

    @GetMapping("/pending-wastage")
    public ResponseEntity<List<QualityInspection>> getPendingWastageActions() {
        return ResponseEntity.ok(qualityInspectionService.getPendingWastageActions());
    }

    @GetMapping("/count/result/{result}")
    public ResponseEntity<Map<String, Object>> countByResult(@PathVariable InspectionResult result) {
        return ResponseEntity.ok(Map.of("result", result, "count", qualityInspectionService.countByResult(result)));
    }

    @PostMapping
    public ResponseEntity<QualityInspection> createInspection(@Valid @RequestBody QualityInspection inspection) {
        return ResponseEntity.status(HttpStatus.CREATED).body(qualityInspectionService.createInspection(inspection));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QualityInspection> updateInspection(@PathVariable Long id, @Valid @RequestBody QualityInspection inspection) {
        QualityInspection updated = qualityInspectionService.updateInspection(id, inspection);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInspection(@PathVariable Long id) {
        qualityInspectionService.deleteInspection(id);
        return ResponseEntity.noContent().build();
    }
}