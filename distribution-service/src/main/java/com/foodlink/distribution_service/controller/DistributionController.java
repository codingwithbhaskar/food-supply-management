package com.foodlink.distribution_service.controller;

import com.foodlink.distribution_service.entity.Distribution;
import com.foodlink.distribution_service.entity.DistributionStatus;
import com.foodlink.distribution_service.exception.ResourceNotFoundException;
import com.foodlink.distribution_service.service.DistributionService;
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
@RequestMapping("/api/distributions")
public class DistributionController {

    private static final String NOT_FOUND = "Distribution not found with id: ";

    @Autowired
    private DistributionService distributionService;

    @GetMapping
    public ResponseEntity<List<Distribution>> getAllDistributions() {
        return ResponseEntity.ok(distributionService.getAllDistributions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Distribution> getDistributionById(@PathVariable Long id) {
        return distributionService.getDistributionById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public ResponseEntity<List<Distribution>> getByBeneficiary(@PathVariable Long beneficiaryId) {
        return ResponseEntity.ok(distributionService.getByBeneficiary(beneficiaryId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Distribution>> getByStatus(@PathVariable DistributionStatus status) {
        return ResponseEntity.ok(distributionService.getByStatus(status));
    }

    @GetMapping("/food-item/{foodItemId}")
    public ResponseEntity<List<Distribution>> getByFoodItem(@PathVariable Long foodItemId) {
        return ResponseEntity.ok(distributionService.getByFoodItem(foodItemId));
    }

    @GetMapping("/centre/{centre}")
    public ResponseEntity<List<Distribution>> getByCentre(@PathVariable String centre) {
        return ResponseEntity.ok(distributionService.getByCentre(centre));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<Distribution>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(distributionService.getByDateRange(startDate, endDate));
    }

    @GetMapping("/food-item/{foodItemId}/total-delivered")
    public ResponseEntity<Map<String, Object>> getTotalDeliveredForFoodItem(@PathVariable Long foodItemId) {
        Double total = distributionService.getTotalDeliveredForFoodItem(foodItemId);
        return ResponseEntity.ok(Map.of("foodItemId", foodItemId, "totalDelivered", total));
    }

    @GetMapping("/beneficiary/{beneficiaryId}/total-delivered")
    public ResponseEntity<Map<String, Object>> getTotalDeliveredForBeneficiary(@PathVariable Long beneficiaryId) {
        Double total = distributionService.getTotalDeliveredForBeneficiary(beneficiaryId);
        return ResponseEntity.ok(Map.of("beneficiaryId", beneficiaryId, "totalDelivered", total));
    }

    @GetMapping("/count/status/{status}")
    public ResponseEntity<Map<String, Object>> countByStatus(@PathVariable DistributionStatus status) {
        long count = distributionService.countByStatus(status);
        return ResponseEntity.ok(Map.of("status", status, "count", count));
    }

    @PostMapping
    public ResponseEntity<Distribution> createDistribution(@Valid @RequestBody Distribution distribution) {
        Distribution saved = distributionService.createDistribution(distribution);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Distribution> updateDistribution(@PathVariable Long id, @Valid @RequestBody Distribution distribution) {
        Distribution updated = distributionService.updateDistribution(id, distribution);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status/{newStatus}")
    public ResponseEntity<Distribution> changeStatus(
            @PathVariable Long id,
            @PathVariable DistributionStatus newStatus,
            @RequestParam(required = false) String actor) {
        Distribution updated = distributionService.changeStatus(id, newStatus, actor);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDistribution(@PathVariable Long id) {
        distributionService.deleteDistribution(id);
        return ResponseEntity.noContent().build();
    }
}