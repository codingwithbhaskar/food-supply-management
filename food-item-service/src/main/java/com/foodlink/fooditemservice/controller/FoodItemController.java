package com.foodlink.fooditemservice.controller;

import com.foodlink.fooditemservice.entity.FoodCategory;
import com.foodlink.fooditemservice.entity.FoodItem;
import com.foodlink.fooditemservice.exception.ResourceNotFoundException;
import com.foodlink.fooditemservice.service.FoodItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food-items")
public class FoodItemController {

    private static final String NOT_FOUND = "Food item not found with id: ";

    @Autowired
    private FoodItemService foodItemService;

    @GetMapping
    public ResponseEntity<List<FoodItem>> getAllFoodItems() {
        return ResponseEntity.ok(foodItemService.getAllFoodItems());
    }

    @GetMapping("/active")
    public ResponseEntity<List<FoodItem>> getActiveFoodItems() {
        return ResponseEntity.ok(foodItemService.getActiveFoodItems());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<FoodItem>> getFoodItemsByCategory(@PathVariable FoodCategory category) {
        return ResponseEntity.ok(foodItemService.getFoodItemsByCategory(category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodItem> getFoodItemById(@PathVariable Long id) {
        return foodItemService.getFoodItemById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND + id));
    }

    @PostMapping
    public ResponseEntity<FoodItem> createFoodItem(@Valid @RequestBody FoodItem foodItem) {
        FoodItem saved = foodItemService.createFoodItem(foodItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoodItem> updateFoodItem(@PathVariable Long id, @Valid @RequestBody FoodItem foodItem) {
        FoodItem updated = foodItemService.updateFoodItem(id, foodItem);
        if (updated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<FoodItem> deactivateFoodItem(@PathVariable Long id) {
        FoodItem deactivated = foodItemService.deactivateFoodItem(id);
        if (deactivated == null) {
            throw new ResourceNotFoundException(NOT_FOUND + id);
        }
        return ResponseEntity.ok(deactivated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFoodItem(@PathVariable Long id) {
        foodItemService.deleteFoodItem(id);
        return ResponseEntity.noContent().build();
    }
}