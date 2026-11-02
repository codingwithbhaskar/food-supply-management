package com.foodlink.quality_wastage_service.controller;

import com.foodlink.quality_wastage_service.entity.WastageReason;
import com.foodlink.quality_wastage_service.entity.WastageRecord;
import com.foodlink.quality_wastage_service.exception.ResourceNotFoundException;
import com.foodlink.quality_wastage_service.service.WastageRecordService;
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
@RequestMapping("/api/wastage-records")
public class WastageRecordController {

    private static final String NOT_FOUND = "Wastage record not found with id: ";

    @Autowired
    private WastageRecordService wastageRecordService;

    @GetMapping
    public ResponseEntity<List<WastageRecord>> getAllWastageRecords() {
        return ResponseEntity.ok(wastageRecordService.getAllWastageRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WastageRecord> getWastageRecordById(@PathVariable Long id) {
        return wastageRecordService.getWastageRecordById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/reason/{reason}")
    public ResponseEntity<List<WastageRecord>> getByReason(@PathVariable WastageReason reason) {
        return ResponseEntity.ok(wastageRecordService.getByReason(reason));
    }

    @GetMapping("/inventory/{inventoryId}")
    public ResponseEntity<List<WastageRecord>> getByInventory(@PathVariable Long inventoryId) {
        return ResponseEntity.ok(wastageRecordService.getByInventory(inventoryId));
    }

    @GetMapping("/food-item/{foodItemId}")
    public ResponseEntity<List<WastageRecord>> getByFoodItem(@PathVariable Long foodItemId) {
        return ResponseEntity.ok(wastageRecordService.getByFoodItem(foodItemId));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<WastageRecord>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(wastageRecordService.getByDateRange(startDate, endDate));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        return ResponseEntity.ok(Map.of(
                "totalQuantityWasted", wastageRecordService.getTotalQuantityWasted(),
                "totalEstimatedLoss", wastageRecordService.getTotalEstimatedLoss()
        ));
    }

    @GetMapping("/summary/by-reason")
    public ResponseEntity<List<Map<String, Object>>> getSummaryByReason() {
        return ResponseEntity.ok(wastageRecordService.getWastageSummaryByReason());
    }

    @GetMapping("/food-item/{foodItemId}/total-wasted")
    public ResponseEntity<Map<String, Object>> getTotalWastedForFoodItem(@PathVariable Long foodItemId) {
        return ResponseEntity.ok(Map.of(
                "foodItemId", foodItemId,
                "totalWasted", wastageRecordService.getTotalWastedForFoodItem(foodItemId)
        ));
    }

    @PostMapping
    public ResponseEntity<WastageRecord> createWastageRecord(@Valid @RequestBody WastageRecord wastageRecord) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wastageRecordService.createWastageRecord(wastageRecord));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WastageRecord> updateWastageRecord(@PathVariable Long id, @Valid @RequestBody WastageRecord wastageRecord) {
        WastageRecord updated = wastageRecordService.updateWastageRecord(id, wastageRecord);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWastageRecord(@PathVariable Long id) {
        wastageRecordService.deleteWastageRecord(id);
        return ResponseEntity.noContent().build();
    }
}