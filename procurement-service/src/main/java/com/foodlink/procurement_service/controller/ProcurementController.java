package com.foodlink.procurement_service.controller;

import com.foodlink.procurement_service.entity.Procurement;
import com.foodlink.procurement_service.entity.ProcurementStatus;
import com.foodlink.procurement_service.exception.ResourceNotFoundException;
import com.foodlink.procurement_service.service.ProcurementService;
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
@RequestMapping("/api/procurements")
public class ProcurementController {

    private static final String NOT_FOUND = "Procurement not found with id: ";

    @Autowired
    private ProcurementService procurementService;

    @GetMapping
    public ResponseEntity<List<Procurement>> getAllProcurements() {
        return ResponseEntity.ok(procurementService.getAllProcurements());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Procurement> getProcurementById(@PathVariable Long id) {
        return procurementService.getProcurementById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Procurement>> getByStatus(@PathVariable ProcurementStatus status) {
        return ResponseEntity.ok(procurementService.getByStatus(status));
    }

    @GetMapping("/food-item/{foodItemId}")
    public ResponseEntity<List<Procurement>> getByFoodItem(@PathVariable Long foodItemId) {
        return ResponseEntity.ok(procurementService.getByFoodItem(foodItemId));
    }

    @GetMapping("/supplier/{supplierName}")
    public ResponseEntity<List<Procurement>> getBySupplier(@PathVariable String supplierName) {
        return ResponseEntity.ok(procurementService.getBySupplier(supplierName));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<Procurement>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(procurementService.getByDateRange(startDate, endDate));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<Procurement>> getOverdueOrders() {
        return ResponseEntity.ok(procurementService.getOverdueOrders());
    }

    /**
     * Two figures, each named for what it counts.
     *
     * This used to return a single "totalProcurementCost" that silently
     * counted delivered orders only, so a system with real orders on the
     * books could report a total of zero.
     */
    @GetMapping("/total-cost")
    public ResponseEntity<Map<String, Object>> getTotalCost() {
        return ResponseEntity.ok(Map.of(
                "deliveredCost", procurementService.getDeliveredProcurementCost(),
                "committedCost", procurementService.getCommittedProcurementCost()));
    }

    @GetMapping("/count/status/{status}")
    public ResponseEntity<Map<String, Object>> countByStatus(@PathVariable ProcurementStatus status) {
        return ResponseEntity.ok(Map.of("status", status, "count", procurementService.countByStatus(status)));
    }

    @PostMapping
    public ResponseEntity<Procurement> createProcurement(@Valid @RequestBody Procurement procurement) {
        return ResponseEntity.status(HttpStatus.CREATED).body(procurementService.createProcurement(procurement));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Procurement> updateProcurement(@PathVariable Long id, @Valid @RequestBody Procurement procurement) {
        Procurement updated = procurementService.updateProcurement(id, procurement);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status/{newStatus}")
    public ResponseEntity<Procurement> changeStatus(
            @PathVariable Long id,
            @PathVariable ProcurementStatus newStatus,
            @RequestParam(required = false) String actor) {
        Procurement updated = procurementService.changeStatus(id, newStatus, actor);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProcurement(@PathVariable Long id) {
        procurementService.deleteProcurement(id);
        return ResponseEntity.noContent().build();
    }
}

