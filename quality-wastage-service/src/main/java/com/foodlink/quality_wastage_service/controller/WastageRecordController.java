package com.foodlink.quality_wastage_service.controller;

import com.foodlink.quality_wastage_service.entity.WastageRecord;
import com.foodlink.quality_wastage_service.service.WastageRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wastage-records")
public class WastageRecordController {

    @Autowired
    private WastageRecordService wastageRecordService;

    @GetMapping
    public List<WastageRecord> getAllWastageRecords() {
        return wastageRecordService.getAllWastageRecords();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WastageRecord> getWastageRecordById(@PathVariable Long id) {
        return wastageRecordService.getWastageRecordById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WastageRecord> createWastageRecord(@RequestBody WastageRecord wastageRecord) {
        WastageRecord saved = wastageRecordService.createWastageRecord(wastageRecord);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WastageRecord> updateWastageRecord(@PathVariable Long id, @RequestBody WastageRecord wastageRecord) {
        WastageRecord updated = wastageRecordService.updateWastageRecord(id, wastageRecord);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWastageRecord(@PathVariable Long id) {
        wastageRecordService.deleteWastageRecord(id);
        return ResponseEntity.noContent().build();
    }
}