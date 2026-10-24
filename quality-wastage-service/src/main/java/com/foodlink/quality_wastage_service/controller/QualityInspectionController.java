package com.foodlink.quality_wastage_service.controller;

import com.foodlink.quality_wastage_service.entity.QualityInspection;
import com.foodlink.quality_wastage_service.service.QualityInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inspections")
public class QualityInspectionController {

    @Autowired
    private QualityInspectionService qualityInspectionService;

    @GetMapping
    public List<QualityInspection> getAllInspections() {
        return qualityInspectionService.getAllInspections();
    }

    @GetMapping("/{id}")
    public ResponseEntity<QualityInspection> getInspectionById(@PathVariable Long id) {
        return qualityInspectionService.getInspectionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<QualityInspection> createInspection(@RequestBody QualityInspection inspection) {
        QualityInspection saved = qualityInspectionService.createInspection(inspection);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<QualityInspection> updateInspection(@PathVariable Long id, @RequestBody QualityInspection inspection) {
        QualityInspection updated = qualityInspectionService.updateInspection(id, inspection);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInspection(@PathVariable Long id) {
        qualityInspectionService.deleteInspection(id);
        return ResponseEntity.noContent().build();
    }
}