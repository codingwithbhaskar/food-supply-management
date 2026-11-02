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

    /**
     * Money actually spent: only orders that reached DELIVERED.
     *
     * Previously named getTotalProcurementCost(), which read as "the cost
     * of all procurements" and caused a dashboard showing two orders worth
     * 42,500 to report a total cost of 0 -- correct, but indistinguishable
     * from a bug. The name now says what it counts.
     */
    @Query("SELECT COALESCE(SUM(p.totalCost), 0) FROM Procurement p WHERE p.status = 'DELIVERED'")
    Double getDeliveredProcurementCost();

    /**
     * Money on the hook: every order that has not been cancelled, whether
     * delivered yet or not. This is the figure a budget holder cares about.
     */
    @Query("SELECT COALESCE(SUM(p.totalCost), 0) FROM Procurement p WHERE p.status <> 'CANCELLED'")
    Double getCommittedProcurementCost();

    @Query("SELECT p FROM Procurement p WHERE p.status = 'ORDERED' AND p.expectedDeliveryDate < :today")
    List<Procurement> findOverdueOrders(@Param("today") LocalDate today);

    long countByStatus(ProcurementStatus status);
}
