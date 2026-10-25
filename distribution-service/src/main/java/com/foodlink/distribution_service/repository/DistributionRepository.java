package com.foodlink.distribution_service.repository;

import com.foodlink.distribution_service.entity.Distribution;
import com.foodlink.distribution_service.entity.DistributionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DistributionRepository extends JpaRepository<Distribution, Long> {

    List<Distribution> findByBeneficiaryId(Long beneficiaryId);

    List<Distribution> findByStatus(DistributionStatus status);

    List<Distribution> findByFoodItemId(Long foodItemId);

    List<Distribution> findByDistributionCentreIgnoreCase(String distributionCentre);

    List<Distribution> findByDistributionDateBetween(LocalDate startDate, LocalDate endDate);

    List<Distribution> findByBeneficiaryIdAndStatus(Long beneficiaryId, DistributionStatus status);

    @Query("SELECT COALESCE(SUM(d.quantity), 0) FROM Distribution d WHERE d.foodItemId = :foodItemId AND d.status = 'DELIVERED'")
    Double getTotalDeliveredQuantityForFoodItem(@Param("foodItemId") Long foodItemId);

    @Query("SELECT COALESCE(SUM(d.quantity), 0) FROM Distribution d WHERE d.beneficiaryId = :beneficiaryId AND d.status = 'DELIVERED'")
    Double getTotalDeliveredQuantityForBeneficiary(@Param("beneficiaryId") Long beneficiaryId);

    long countByStatus(DistributionStatus status);
}