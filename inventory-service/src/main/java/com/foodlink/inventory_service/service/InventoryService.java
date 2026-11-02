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
            // A quarantined batch is on a quality hold. This method recalculated
            // status from quantity and expiry, and calculateStockStatus never
            // returns QUARANTINED, so an unrelated edit silently released the hold.
            boolean wasQuarantined = existing.getStatus() == StockStatus.QUARANTINED;

            existing.setFoodItemId(updated.getFoodItemId());
            existing.setBatchNumber(updated.getBatchNumber());
            existing.setQuantity(updated.getQuantity());
            existing.setMinStockLevel(updated.getMinStockLevel());
            existing.setExpiryDate(updated.getExpiryDate());
            existing.setReceivedDate(updated.getReceivedDate());
            existing.setSupplierBatchRef(updated.getSupplierBatchRef());
            existing.setStorageLocation(updated.getStorageLocation());
            // createInventory defaults these; this path left them null, so an
            // update could leave a row in a state a create would never produce.
            if (existing.getMinStockLevel() == null) {
                existing.setMinStockLevel(0.0);
            }
            if (existing.getReceivedDate() == null) {
                existing.setReceivedDate(LocalDate.now());
            }
            existing.setLastUpdatedDate(LocalDate.now());
            existing.setStatus(wasQuarantined ? StockStatus.QUARANTINED : calculateStockStatus(existing));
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

            // Stock can be added to a held or expired batch (a correction, or
            // goods coming back), but nothing may be issued out of one. The rule
            // lives here, with the data it protects, rather than in every caller:
            // distribution-service relies on it when dispatching.
            if (adjustment < 0) {
                if (existing.getStatus() == StockStatus.QUARANTINED) {
                    throw new IllegalArgumentException(
                            "Cannot issue stock from batch " + id + ": it is quarantined");
                }
                if (existing.getStatus() == StockStatus.EXPIRED) {
                    throw new IllegalArgumentException(
                            "Cannot issue stock from batch " + id + ": it expired on "
                                    + existing.getExpiryDate());
                }
            }

            boolean wasQuarantined = existing.getStatus() == StockStatus.QUARANTINED;

            existing.setQuantity(newQuantity);
            existing.setLastUpdatedDate(LocalDate.now());
            // calculateStockStatus never returns QUARANTINED, so recalculating
            // unconditionally released a quality hold as a side effect of adding
            // stock back to the batch.
            existing.setStatus(wasQuarantined ? StockStatus.QUARANTINED : calculateStockStatus(existing));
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
            // Releasing a batch that was never quarantined used to answer 200 and
            // quietly recalculate its status, so a mistaken call looked successful.
            if (existing.getStatus() != StockStatus.QUARANTINED) {
                throw new IllegalArgumentException(
                        "Batch " + id + " is not in quarantine (status: " + existing.getStatus() + ")");
            }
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