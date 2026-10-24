package com.foodlink.quality_wastage_service.service;

import com.foodlink.quality_wastage_service.entity.QualityInspection;
import com.foodlink.quality_wastage_service.repository.QualityInspectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public QualityInspection createInspection(QualityInspection inspection) {
        return qualityInspectionRepository.save(inspection);
    }

    public QualityInspection updateInspection(Long id, QualityInspection updatedInspection) {
        return qualityInspectionRepository.findById(id).map(existing -> {
            existing.setInventoryId(updatedInspection.getInventoryId());
            existing.setInspectionDate(updatedInspection.getInspectionDate());
            existing.setInspectedBy(updatedInspection.getInspectedBy());
            existing.setResult(updatedInspection.getResult());
            existing.setRemarks(updatedInspection.getRemarks());
            return qualityInspectionRepository.save(existing);
        }).orElse(null);
    }

    public void deleteInspection(Long id) {
        qualityInspectionRepository.deleteById(id);
    }
}