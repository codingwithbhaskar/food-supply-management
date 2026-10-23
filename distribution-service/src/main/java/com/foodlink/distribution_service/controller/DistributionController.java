package com.foodlink.distribution_service.controller;

import com.foodlink.distribution_service.entity.Distribution;
import com.foodlink.distribution_service.service.DistributionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/distributions")
public class DistributionController {

    @Autowired
    private DistributionService distributionService;

    @GetMapping
    public List<Distribution> getAllDistributions() {
        return distributionService.getAllDistributions();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Distribution> getDistributionById(@PathVariable Long id) {
        return distributionService.getDistributionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Distribution> createDistribution(@RequestBody Distribution distribution) {
        Distribution saved = distributionService.createDistribution(distribution);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Distribution> updateDistribution(@PathVariable Long id, @RequestBody Distribution distribution) {
        Distribution updated = distributionService.updateDistribution(id, distribution);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDistribution(@PathVariable Long id) {
        distributionService.deleteDistribution(id);
        return ResponseEntity.noContent().build();
    }
}