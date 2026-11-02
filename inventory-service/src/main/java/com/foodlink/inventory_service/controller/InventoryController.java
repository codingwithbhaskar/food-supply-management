package com.foodlink.inventory_service.controller;

import com.foodlink.inventory_service.entity.Inventory;
import com.foodlink.inventory_service.entity.StockStatus;
import com.foodlink.inventory_service.exception.ResourceNotFoundException;
import com.foodlink.inventory_service.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final String NOT_FOUND = "Inventory record not found with id: ";

    @Autowired
    private InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inventory> getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Inventory>> getByStatus(@PathVariable StockStatus status) {
        return ResponseEntity.ok(inventoryService.getInventoryByStatus(status));
    }

    @GetMapping("/food-item/{foodItemId}")
    public ResponseEntity<List<Inventory>> getByFoodItem(@PathVariable Long foodItemId) {
        return ResponseEntity.ok(inventoryService.getInventoryByFoodItem(foodItemId));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<Inventory>> getLowStockItems() {
        return ResponseEntity.ok(inventoryService.getLowStockItems());
    }

    @GetMapping("/expired")
    public ResponseEntity<List<Inventory>> getExpiredItems() {
        return ResponseEntity.ok(inventoryService.getExpiredItems());
    }

    @GetMapping("/expiring-soon")
    public ResponseEntity<List<Inventory>> getExpiringSoon(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(inventoryService.getItemsExpiringWithinDays(days));
    }

    @GetMapping("/food-item/{foodItemId}/total-available")
    public ResponseEntity<Map<String, Object>> getTotalAvailable(@PathVariable Long foodItemId) {
        Double total = inventoryService.getTotalAvailableQuantity(foodItemId);
        return ResponseEntity.ok(Map.of("foodItemId", foodItemId, "totalAvailableQuantity", total));
    }

    @PostMapping
    public ResponseEntity<Inventory> createInventory(@Valid @RequestBody Inventory inventory) {
        Inventory saved = inventoryService.createInventory(inventory);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Inventory> updateInventory(@PathVariable Long id, @Valid @RequestBody Inventory inventory) {
        Inventory updated = inventoryService.updateInventory(id, inventory);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/adjust")
    public ResponseEntity<Inventory> adjustStock(@PathVariable Long id, @RequestParam Double adjustment) {
        Inventory adjusted = inventoryService.adjustStock(id, adjustment);
        if (adjusted == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(adjusted);
    }

    @PatchMapping("/{id}/quarantine")
    public ResponseEntity<Inventory> quarantineStock(@PathVariable Long id) {
        Inventory quarantined = inventoryService.quarantineStock(id);
        if (quarantined == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(quarantined);
    }

    @PatchMapping("/{id}/release-quarantine")
    public ResponseEntity<Inventory> releaseFromQuarantine(@PathVariable Long id) {
        Inventory released = inventoryService.releaseFromQuarantine(id);
        if (released == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(released);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return ResponseEntity.noContent().build();
    }
}