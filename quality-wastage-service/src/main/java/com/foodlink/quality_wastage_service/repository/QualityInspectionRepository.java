package com.foodlink.quality_wastage_service.repository;

import com.foodlink.quality_wastage_service.entity.InspectionResult;
import com.foodlink.quality_wastage_service.entity.QualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {

    List<QualityInspection> findByResult(InspectionResult result);

    List<QualityInspection> findByInventoryId(Long inventoryId);

    List<QualityInspection> findByFoodItemId(Long foodItemId);

    List<QualityInspection> findByInspectionDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT q FROM QualityInspection q WHERE q.result <> 'PASSED' AND q.wastageRecorded = false")
    List<QualityInspection> findFailedInspectionsPendingWastage();

    long countByResult(InspectionResult result);
}