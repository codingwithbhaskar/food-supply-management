package com.foodlink.procurement_service.repository;

import com.foodlink.procurement_service.entity.Procurement;
import com.foodlink.procurement_service.entity.ProcurementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProcurementRepository extends JpaRepository<Procurement, Long> {

    List<Procurement> findByStatus(ProcurementStatus status);

    List<Procurement> findByFoodItemId(Long foodItemId);

    List<Procurement> findBySupplierNameIgnoreCase(String supplierName);

    List<Procurement> findByOrderDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COALESCE(SUM(p.totalCost), 0) FROM Procurement p WHERE p.status = 'DELIVERED'")
    Double getTotalProcurementCost();

    @Query("SELECT p FROM Procurement p WHERE p.status = 'ORDERED' AND p.expectedDeliveryDate < :today")
    List<Procurement> findOverdueOrders(@Param("today") LocalDate today);

    long countByStatus(ProcurementStatus status);
}