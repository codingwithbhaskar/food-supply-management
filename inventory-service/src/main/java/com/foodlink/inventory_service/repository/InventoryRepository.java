package com.foodlink.inventory_service.repository;

import com.foodlink.inventory_service.entity.Inventory;
import com.foodlink.inventory_service.entity.StockStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByStatus(StockStatus status);

    List<Inventory> findByFoodItemId(Long foodItemId);

    List<Inventory> findByExpiryDateBefore(LocalDate date);

    List<Inventory> findByExpiryDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT i FROM Inventory i WHERE i.quantity < i.minStockLevel AND i.quantity > 0")
    List<Inventory> findLowStockItems();

    @Query("SELECT COALESCE(SUM(i.quantity), 0) FROM Inventory i WHERE i.foodItemId = :foodItemId AND i.status = 'AVAILABLE'")
    Double getTotalAvailableQuantityForFoodItem(@Param("foodItemId") Long foodItemId);
}