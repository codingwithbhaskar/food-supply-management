package com.foodlink.quality_wastage_service.repository;

import com.foodlink.quality_wastage_service.entity.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {
}