package com.foodlink.quality_wastage_service.repository;

import com.foodlink.quality_wastage_service.entity.WastageReason;
import com.foodlink.quality_wastage_service.entity.WastageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WastageRecordRepository extends JpaRepository<WastageRecord, Long> {

    List<WastageRecord> findByReason(WastageReason reason);

    List<WastageRecord> findByInventoryId(Long inventoryId);

    List<WastageRecord> findByFoodItemId(Long foodItemId);

    List<WastageRecord> findByInspectionId(Long inspectionId);

    List<WastageRecord> findByWastageDateBetween(LocalDate startDate, LocalDate endDate);

    boolean existsByInspectionId(Long inspectionId);

    @Query("SELECT COALESCE(SUM(w.quantityWasted), 0) FROM WastageRecord w")
    Double getTotalQuantityWasted();

    @Query("SELECT COALESCE(SUM(w.estimatedLossValue), 0) FROM WastageRecord w")
    Double getTotalEstimatedLoss();

    @Query("SELECT COALESCE(SUM(w.quantityWasted), 0) FROM WastageRecord w WHERE w.foodItemId = :foodItemId")
    Double getTotalWastedForFoodItem(@Param("foodItemId") Long foodItemId);

    @Query("SELECT w.reason, COUNT(w), COALESCE(SUM(w.quantityWasted), 0) FROM WastageRecord w GROUP BY w.reason")
    List<Object[]> getWastageSummaryByReason();
}