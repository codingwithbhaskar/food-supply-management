package com.foodlink.beneficiary_service.controller;

import com.foodlink.beneficiary_service.entity.Beneficiary;
import com.foodlink.beneficiary_service.entity.BeneficiaryCategory;
import com.foodlink.beneficiary_service.entity.EligibilityStatus;
import com.foodlink.beneficiary_service.exception.ResourceNotFoundException;
import com.foodlink.beneficiary_service.service.BeneficiaryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    private static final String NOT_FOUND = "Beneficiary not found with id: ";

    @Autowired
    private BeneficiaryService beneficiaryService;

    @GetMapping
    public ResponseEntity<List<Beneficiary>> getAllBeneficiaries() {
        return ResponseEntity.ok(beneficiaryService.getAllBeneficiaries());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Beneficiary>> getActiveBeneficiaries() {
        return ResponseEntity.ok(beneficiaryService.getActiveBeneficiaries());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Beneficiary>> getByCategory(@PathVariable BeneficiaryCategory category) {
        return ResponseEntity.ok(beneficiaryService.getBeneficiariesByCategory(category));
    }

    @GetMapping("/eligibility/{status}")
    public ResponseEntity<List<Beneficiary>> getByEligibility(@PathVariable EligibilityStatus status) {
        return ResponseEntity.ok(beneficiaryService.getBeneficiariesByEligibility(status));
    }

    @GetMapping("/location/{location}")
    public ResponseEntity<List<Beneficiary>> getByLocation(@PathVariable String location) {
        return ResponseEntity.ok(beneficiaryService.getBeneficiariesByLocation(location));
    }

    @GetMapping("/count/eligibility/{status}")
    public ResponseEntity<Map<String, Object>> countByEligibility(@PathVariable EligibilityStatus status) {
        long count = beneficiaryService.countByEligibility(status);
        return ResponseEntity.ok(Map.of("status", status, "count", count));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficiary> getBeneficiaryById(@PathVariable Long id) {
        return beneficiaryService.getBeneficiaryById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @PostMapping
    public ResponseEntity<Beneficiary> createBeneficiary(@Valid @RequestBody Beneficiary beneficiary) {
        Beneficiary saved = beneficiaryService.createBeneficiary(beneficiary);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Beneficiary> updateBeneficiary(@PathVariable Long id, @Valid @RequestBody Beneficiary beneficiary) {
        Beneficiary updated = beneficiaryService.updateBeneficiary(id, beneficiary);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/eligibility/{status}")
    public ResponseEntity<Beneficiary> updateEligibility(@PathVariable Long id, @PathVariable EligibilityStatus status) {
        Beneficiary updated = beneficiaryService.updateEligibilityStatus(id, status);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Beneficiary> deactivateBeneficiary(@PathVariable Long id) {
        Beneficiary deactivated = beneficiaryService.deactivateBeneficiary(id);
        if (deactivated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(deactivated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBeneficiary(@PathVariable Long id) {
        beneficiaryService.deleteBeneficiary(id);
        return ResponseEntity.noContent().build();
    }
}