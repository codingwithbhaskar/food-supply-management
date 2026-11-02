package com.foodlink.nutrition_programme_service.controller;

import com.foodlink.nutrition_programme_service.entity.EnrollmentStatus;
import com.foodlink.nutrition_programme_service.entity.ProgrammeEnrollment;
import com.foodlink.nutrition_programme_service.exception.ResourceNotFoundException;
import com.foodlink.nutrition_programme_service.service.ProgrammeEnrollmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
public class ProgrammeEnrollmentController {

    private static final String NOT_FOUND = "Enrollment not found with id: ";

    @Autowired
    private ProgrammeEnrollmentService programmeEnrollmentService;

    @GetMapping
    public ResponseEntity<List<ProgrammeEnrollment>> getAllEnrollments() {
        return ResponseEntity.ok(programmeEnrollmentService.getAllEnrollments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProgrammeEnrollment> getEnrollmentById(@PathVariable Long id) {
        return programmeEnrollmentService.getEnrollmentById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/programme/{programmeId}")
    public ResponseEntity<List<ProgrammeEnrollment>> getByProgramme(@PathVariable Long programmeId) {
        return ResponseEntity.ok(programmeEnrollmentService.getByProgramme(programmeId));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public ResponseEntity<List<ProgrammeEnrollment>> getByBeneficiary(@PathVariable Long beneficiaryId) {
        return ResponseEntity.ok(programmeEnrollmentService.getByBeneficiary(beneficiaryId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ProgrammeEnrollment>> getByStatus(@PathVariable EnrollmentStatus status) {
        return ResponseEntity.ok(programmeEnrollmentService.getByStatus(status));
    }

    @GetMapping("/programme/{programmeId}/stats")
    public ResponseEntity<Map<String, Object>> getProgrammeStats(@PathVariable Long programmeId) {
        return ResponseEntity.ok(Map.of(
                "programmeId", programmeId,
                "totalEnrolled", programmeEnrollmentService.countTotalInProgramme(programmeId),
                "activeEnrollments", programmeEnrollmentService.countActiveInProgramme(programmeId)
        ));
    }

    @PostMapping
    public ResponseEntity<ProgrammeEnrollment> createEnrollment(@Valid @RequestBody ProgrammeEnrollment enrollment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(programmeEnrollmentService.createEnrollment(enrollment));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProgrammeEnrollment> updateEnrollment(@PathVariable Long id, @Valid @RequestBody ProgrammeEnrollment enrollment) {
        ProgrammeEnrollment updated = programmeEnrollmentService.updateEnrollment(id, enrollment);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status/{newStatus}")
    public ResponseEntity<ProgrammeEnrollment> changeStatus(@PathVariable Long id, @PathVariable EnrollmentStatus newStatus) {
        ProgrammeEnrollment updated = programmeEnrollmentService.changeStatus(id, newStatus);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        programmeEnrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}