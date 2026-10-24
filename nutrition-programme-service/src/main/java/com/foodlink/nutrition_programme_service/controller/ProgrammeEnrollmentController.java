package com.foodlink.nutrition_programme_service.controller;

import com.foodlink.nutrition_programme_service.entity.ProgrammeEnrollment;
import com.foodlink.nutrition_programme_service.service.ProgrammeEnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class ProgrammeEnrollmentController {

    @Autowired
    private ProgrammeEnrollmentService programmeEnrollmentService;

    @GetMapping
    public List<ProgrammeEnrollment> getAllEnrollments() {
        return programmeEnrollmentService.getAllEnrollments();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProgrammeEnrollment> getEnrollmentById(@PathVariable Long id) {
        return programmeEnrollmentService.getEnrollmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProgrammeEnrollment> createEnrollment(@RequestBody ProgrammeEnrollment enrollment) {
        ProgrammeEnrollment saved = programmeEnrollmentService.createEnrollment(enrollment);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProgrammeEnrollment> updateEnrollment(@PathVariable Long id, @RequestBody ProgrammeEnrollment enrollment) {
        ProgrammeEnrollment updated = programmeEnrollmentService.updateEnrollment(id, enrollment);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        programmeEnrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}