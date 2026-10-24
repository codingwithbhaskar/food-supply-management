package com.foodlink.quality_wastage_service.service;

import com.foodlink.quality_wastage_service.entity.WastageRecord;
import com.foodlink.quality_wastage_service.repository.WastageRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WastageRecordService {

    @Autowired
    private WastageRecordRepository wastageRecordRepository;

    public List<WastageRecord> getAllWastageRecords() {
        return wastageRecordRepository.findAll();
    }

    public Optional<WastageRecord> getWastageRecordById(Long id) {
        return wastageRecordRepository.findById(id);
    }

    public WastageRecord createWastageRecord(WastageRecord wastageRecord) {
        return wastageRecordRepository.save(wastageRecord);
    }

    public WastageRecord updateWastageRecord(Long id, WastageRecord updatedRecord) {
        return wastageRecordRepository.findById(id).map(existing -> {
            existing.setInspectionId(updatedRecord.getInspectionId());
            existing.setInventoryId(updatedRecord.getInventoryId());
            existing.setQuantityWasted(updatedRecord.getQuantityWasted());
            existing.setReason(updatedRecord.getReason());
            existing.setWastageDate(updatedRecord.getWastageDate());
            existing.setCorrectiveAction(updatedRecord.getCorrectiveAction());
            existing.setActionTakenBy(updatedRecord.getActionTakenBy());
            return wastageRecordRepository.save(existing);
        }).orElse(null);
    }

    public void deleteWastageRecord(Long id) {
        wastageRecordRepository.deleteById(id);
    }
}