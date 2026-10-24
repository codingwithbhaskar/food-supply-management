package com.foodlink.quality_wastage_service.repository;

import com.foodlink.quality_wastage_service.entity.WastageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WastageRecordRepository extends JpaRepository<WastageRecord, Long> {
}