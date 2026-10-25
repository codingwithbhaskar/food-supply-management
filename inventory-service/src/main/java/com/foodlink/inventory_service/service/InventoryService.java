package com.foodlink.inventory_service.service;

import com.foodlink.inventory_service.entity.Inventory;
import com.foodlink.inventory_service.entity.StockStatus;
import com.foodlink.inventory_service.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Optional<Inventory> getInventoryById(Long id) {
        return inventoryRepository.findById(id);
    }

    public List<Inventory> getInventoryByStatus(StockStatus status) {
        return inventoryRepository.findByStatus(status);
    }

    public List<Inventory> getInventoryByFoodItem(Long foodItemId) {
        return inventoryRepository.findByFoodItemId(foodItemId);
    }

    public List<Inventory> getLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }

    public List<Inventory> getExpiredItems() {
        return inventoryRepository.findByExpiryDateBefore(LocalDate.now());
    }

    public List<Inventory> getItemsExpiringWithinDays(int days) {
        LocalDate today = LocalDate.now();
        return inventoryRepository.findByExpiryDateBetween(today, today.plusDays(days));
    }

    public Double getTotalAvailableQuantity(Long foodItemId) {
        return inventoryRepository.getTotalAvailableQuantityForFoodItem(foodItemId);
    }

    public Inventory createInventory(Inventory inventory) {
        if (inventory.getReceivedDate() == null) {
            inventory.setReceivedDate(LocalDate.now());
        }
        if (inventory.getMinStockLevel() == null) {
            inventory.setMinStockLevel(0.0);
        }
        inventory.setLastUpdatedDate(LocalDate.now());
        inventory.setStatus(calculateStockStatus(inventory));
        return inventoryRepository.save(inventory);
    }

    public Inventory updateInventory(Long id, Inventory updated) {
        return inventoryRepository.findById(id).map(existing -> {
            existing.setFoodItemId(updated.getFoodItemId());
            existing.setBatchNumber(updated.getBatchNumber());
            existing.setQuantity(updated.getQuantity());
            existing.setMinStockLevel(updated.getMinStockLevel());
            existing.setExpiryDate(updated.getExpiryDate());
            existing.setReceivedDate(updated.getReceivedDate());
            existing.setSupplierBatchRef(updated.getSupplierBatchRef());
            existing.setStorageLocation(updated.getStorageLocation());
            existing.setLastUpdatedDate(LocalDate.now());
            existing.setStatus(calculateStockStatus(existing));
            return inventoryRepository.save(existing);
        }).orElse(null);
    }

    public Inventory adjustStock(Long id, Double adjustment) {
        return inventoryRepository.findById(id).map(existing -> {
            double newQuantity = existing.getQuantity() + adjustment;

            if (newQuantity < 0) {
                throw new IllegalArgumentException(
                        "Insufficient stock. Available: " + existing.getQuantity()
                                + ", requested reduction: " + Math.abs(adjustment));
            }

            existing.setQuantity(newQuantity);
            existing.setLastUpdatedDate(LocalDate.now());
            existing.setStatus(calculateStockStatus(existing));
            return inventoryRepository.save(existing);
        }).orElse(null);
    }

    public Inventory quarantineStock(Long id) {
        return inventoryRepository.findById(id).map(existing -> {
            existing.setStatus(StockStatus.QUARANTINED);
            existing.setLastUpdatedDate(LocalDate.now());
            return inventoryRepository.save(existing);
        }).orElse(null);
    }

    public Inventory releaseFromQuarantine(Long id) {
        return inventoryRepository.findById(id).map(existing -> {
            existing.setLastUpdatedDate(LocalDate.now());
            existing.setStatus(calculateStockStatus(existing));
            return inventoryRepository.save(existing);
        }).orElse(null);
    }

    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }

    private StockStatus calculateStockStatus(Inventory inventory) {
        if (inventory.getQuantity() == null || inventory.getQuantity() <= 0) {
            return StockStatus.DEPLETED;
        }
        if (inventory.getExpiryDate() != null && inventory.getExpiryDate().isBefore(LocalDate.now())) {
            return StockStatus.EXPIRED;
        }
        if (inventory.getMinStockLevel() != null
                && inventory.getQuantity() < inventory.getMinStockLevel()) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.AVAILABLE;
    }
}