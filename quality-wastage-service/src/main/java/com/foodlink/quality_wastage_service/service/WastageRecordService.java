package com.foodlink.quality_wastage_service.service;

import com.foodlink.quality_wastage_service.entity.InspectionResult;
import com.foodlink.quality_wastage_service.entity.QualityInspection;
import com.foodlink.quality_wastage_service.entity.WastageReason;
import com.foodlink.quality_wastage_service.entity.WastageRecord;
import com.foodlink.quality_wastage_service.repository.QualityInspectionRepository;
import com.foodlink.quality_wastage_service.repository.WastageRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class WastageRecordService {

    @Autowired
    private WastageRecordRepository wastageRecordRepository;

    @Autowired
    private QualityInspectionRepository qualityInspectionRepository;

    @Autowired
    private QualityInspectionService qualityInspectionService;

    public List<WastageRecord> getAllWastageRecords() {
        return wastageRecordRepository.findAll();
    }

    public Optional<WastageRecord> getWastageRecordById(Long id) {
        return wastageRecordRepository.findById(id);
    }

    public List<WastageRecord> getByReason(WastageReason reason) {
        return wastageRecordRepository.findByReason(reason);
    }

    public List<WastageRecord> getByInventory(Long inventoryId) {
        return wastageRecordRepository.findByInventoryId(inventoryId);
    }

    public List<WastageRecord> getByFoodItem(Long foodItemId) {
        return wastageRecordRepository.findByFoodItemId(foodItemId);
    }

    public List<WastageRecord> getByDateRange(LocalDate startDate, LocalDate endDate) {
        return wastageRecordRepository.findByWastageDateBetween(startDate, endDate);
    }

    public Double getTotalQuantityWasted() {
        return wastageRecordRepository.getTotalQuantityWasted();
    }

    public Double getTotalEstimatedLoss() {
        return wastageRecordRepository.getTotalEstimatedLoss();
    }

    public Double getTotalWastedForFoodItem(Long foodItemId) {
        return wastageRecordRepository.getTotalWastedForFoodItem(foodItemId);
    }

    public List<Map<String, Object>> getWastageSummaryByReason() {
        List<Object[]> rows = wastageRecordRepository.getWastageSummaryByReason();
        List<Map<String, Object>> summary = new ArrayList<>();
        for (Object[] row : rows) {
            summary.add(Map.of(
                    "reason", row[0],
                    "recordCount", row[1],
                    "totalQuantity", row[2]
            ));
        }
        return summary;
    }

    public WastageRecord createWastageRecord(WastageRecord wastageRecord) {
        QualityInspection inspection = qualityInspectionRepository
                .findById(wastageRecord.getInspectionId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inspection not found with ID: " + wastageRecord.getInspectionId()));

        if (inspection.getResult() == InspectionResult.PASSED) {
            throw new IllegalArgumentException(
                    "Cannot record wastage against an inspection that PASSED");
        }

        if (wastageRecordRepository.existsByInspectionId(wastageRecord.getInspectionId())) {
            throw new IllegalArgumentException(
                    "A wastage record already exists for inspection " + wastageRecord.getInspectionId());
        }

        if (inspection.getQuantityInspected() != null
                && wastageRecord.getQuantityWasted() > inspection.getQuantityInspected()) {
            throw new IllegalArgumentException(
                    "Quantity wasted (" + wastageRecord.getQuantityWasted()
                            + ") cannot exceed quantity inspected (" + inspection.getQuantityInspected() + ")");
        }

        if (wastageRecord.getWastageDate() == null) {
            wastageRecord.setWastageDate(LocalDate.now());
        }
        if (wastageRecord.getWastageDate().isBefore(inspection.getInspectionDate())) {
            throw new IllegalArgumentException(
                    "Wastage date cannot be before the inspection date");
        }

        if (wastageRecord.getFoodItemId() == null) {
            wastageRecord.setFoodItemId(inspection.getFoodItemId());
        }
        if (wastageRecord.getInventoryId() == null) {
            wastageRecord.setInventoryId(inspection.getInventoryId());
        }

        WastageRecord saved = wastageRecordRepository.save(wastageRecord);
        qualityInspectionService.markWastageRecorded(inspection.getId());
        return saved;
    }

    public WastageRecord updateWastageRecord(Long id, WastageRecord updated) {
        return wastageRecordRepository.findById(id).map(existing -> {
            existing.setQuantityWasted(updated.getQuantityWasted());
            existing.setEstimatedLossValue(updated.getEstimatedLossValue());
            existing.setReason(updated.getReason());
            existing.setCorrectiveAction(updated.getCorrectiveAction());
            existing.setActionTakenBy(updated.getActionTakenBy());
            return wastageRecordRepository.save(existing);
        }).orElse(null);
    }

    public void deleteWastageRecord(Long id) {
        wastageRecordRepository.deleteById(id);
    }
}