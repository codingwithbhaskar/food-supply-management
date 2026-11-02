package com.foodlink.quality_wastage_service.service;

import com.foodlink.quality_wastage_service.entity.InspectionResult;
import com.foodlink.quality_wastage_service.entity.QualityInspection;
import com.foodlink.quality_wastage_service.repository.QualityInspectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class QualityInspectionService {

    @Autowired
    private QualityInspectionRepository qualityInspectionRepository;

    public List<QualityInspection> getAllInspections() {
        return qualityInspectionRepository.findAll();
    }

    public Optional<QualityInspection> getInspectionById(Long id) {
        return qualityInspectionRepository.findById(id);
    }

    public List<QualityInspection> getByResult(InspectionResult result) {
        return qualityInspectionRepository.findByResult(result);
    }

    public List<QualityInspection> getByInventory(Long inventoryId) {
        return qualityInspectionRepository.findByInventoryId(inventoryId);
    }

    public List<QualityInspection> getByFoodItem(Long foodItemId) {
        return qualityInspectionRepository.findByFoodItemId(foodItemId);
    }

    public List<QualityInspection> getByDateRange(LocalDate startDate, LocalDate endDate) {
        return qualityInspectionRepository.findByInspectionDateBetween(startDate, endDate);
    }

    public List<QualityInspection> getPendingWastageActions() {
        return qualityInspectionRepository.findFailedInspectionsPendingWastage();
    }

    public long countByResult(InspectionResult result) {
        return qualityInspectionRepository.countByResult(result);
    }

    public QualityInspection createInspection(QualityInspection inspection) {
        if (inspection.getInspectionDate() == null) {
            inspection.setInspectionDate(LocalDate.now());
        }
        if (inspection.getInspectionDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Inspection date cannot be in the future");
        }
        if (inspection.getWastageRecorded() == null) {
            inspection.setWastageRecorded(false);
        }
        return qualityInspectionRepository.save(inspection);
    }

    public QualityInspection updateInspection(Long id, QualityInspection updated) {
        return qualityInspectionRepository.findById(id).map(existing -> {
            if (Boolean.TRUE.equals(existing.getWastageRecorded())) {
                throw new IllegalArgumentException(
                        "Cannot modify an inspection that already has a wastage record linked to it");
            }
            // createInspection refuses a future inspection date; this path did not.
            if (updated.getInspectionDate() != null
                    && updated.getInspectionDate().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Inspection date cannot be in the future");
            }
            // The wastage flag is maintained by WastageRecordService.
            rejectChange("wastageRecorded", updated.getWastageRecorded(), existing.getWastageRecorded());

            existing.setInventoryId(updated.getInventoryId());
            existing.setFoodItemId(updated.getFoodItemId());
            existing.setInspectionDate(updated.getInspectionDate());
            existing.setInspectedBy(updated.getInspectedBy());
            existing.setQuantityInspected(updated.getQuantityInspected());
            existing.setResult(updated.getResult());
            existing.setRemarks(updated.getRemarks());
            return qualityInspectionRepository.save(existing);
        }).orElse(null);
    }

    public void markWastageRecorded(Long inspectionId) {
        qualityInspectionRepository.findById(inspectionId).ifPresent(inspection -> {
            inspection.setWastageRecorded(true);
            qualityInspectionRepository.save(inspection);
        });
    }

    /**
     * Fields this update does not apply are rejected rather than silently
     * discarded. A client that sends the record back unchanged (the usual
     * GET-then-PUT round trip) passes, because only an attempted change
     * fails. Previously such a field was dropped without a word and the
     * caller got 200 with the old value still stored.
     */
    private static void rejectChange(String field, Object incoming, Object current) {
        if (incoming != null && !incoming.equals(current)) {
            throw new IllegalArgumentException(
                    "Field '" + field + "' cannot be changed through this update"
                            + " (current value: " + current + ").");
        }
    }

    public void deleteInspection(Long id) {
        qualityInspectionRepository.deleteById(id);
    }
}