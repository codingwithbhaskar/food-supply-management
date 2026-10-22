package com.foodlink.inventory_service.service;

import com.foodlink.inventory_service.entity.Inventory;
import com.foodlink.inventory_service.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public Inventory createInventory(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    public Inventory updateInventory(Long id, Inventory updatedInventory) {
        return inventoryRepository.findById(id).map(existing->{
            existing.setFoodItemId(updatedInventory.getFoodItemId());
            existing.setQuantity(updatedInventory.getQuantity());
            existing.setBatchNumber(updatedInventory.getBatchNumber());
            existing.setExpiryDate(updatedInventory.getExpiryDate());
            existing.setMinStockLevel(updatedInventory.getMinStockLevel());
            return inventoryRepository.save(updatedInventory);
        }).orElse(null);
    }

    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }
}
