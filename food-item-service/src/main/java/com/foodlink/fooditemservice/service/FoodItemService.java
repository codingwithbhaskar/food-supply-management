package com.foodlink.fooditemservice.service;

import com.foodlink.fooditemservice.entity.FoodCategory;
import com.foodlink.fooditemservice.entity.FoodItem;
import com.foodlink.fooditemservice.exception.DuplicateResourceException;
import com.foodlink.fooditemservice.repository.FoodItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FoodItemService {

    @Autowired
    private FoodItemRepository foodItemRepository;

    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    public List<FoodItem> getActiveFoodItems() {
        return foodItemRepository.findByIsActiveTrue();
    }

    public List<FoodItem> getFoodItemsByCategory(FoodCategory category) {
        return foodItemRepository.findByCategory(category);
    }

    public Optional<FoodItem> getFoodItemById(Long id) {
        return foodItemRepository.findById(id);
    }

    public FoodItem createFoodItem(FoodItem foodItem) {
        if (foodItemRepository.existsByNameIgnoreCase(foodItem.getName())) {
            throw new DuplicateResourceException("Food item already exists with name: " + foodItem.getName());
        }
        if (foodItem.getIsActive() == null) {
            foodItem.setIsActive(true);
        }
        return foodItemRepository.save(foodItem);
    }

    public FoodItem updateFoodItem(Long id, FoodItem updatedItem) {
        return foodItemRepository.findById(id).map(existing -> {
            // The name column is UNIQUE. Only createFoodItem checked for a clash,
            // so renaming onto an existing name reached the database and came back
            // as an unhandled constraint violation -- a 500 for a client mistake.
            if (foodItemRepository.existsByNameIgnoreCaseAndIdNot(updatedItem.getName(), id)) {
                throw new DuplicateResourceException(
                        "Food item already exists with name: " + updatedItem.getName());
            }
            existing.setName(updatedItem.getName());
            existing.setCategory(updatedItem.getCategory());
            existing.setUnitOfMeasure(updatedItem.getUnitOfMeasure());
            existing.setCaloriesPerUnit(updatedItem.getCaloriesPerUnit());
            existing.setProteinGrams(updatedItem.getProteinGrams());
            existing.setCarbohydratesGrams(updatedItem.getCarbohydratesGrams());
            existing.setFatGrams(updatedItem.getFatGrams());
            existing.setRecommendedQuantity(updatedItem.getRecommendedQuantity());
            existing.setShelfLifeDays(updatedItem.getShelfLifeDays());
            existing.setStorageInstructions(updatedItem.getStorageInstructions());
            if (updatedItem.getIsActive() != null) {
                existing.setIsActive(updatedItem.getIsActive());
            }
            return foodItemRepository.save(existing);
        }).orElse(null);
    }

    public FoodItem deactivateFoodItem(Long id) {
        return foodItemRepository.findById(id).map(existing -> {
            existing.setIsActive(false);
            return foodItemRepository.save(existing);
        }).orElse(null);
    }

    public void deleteFoodItem(Long id) {
        foodItemRepository.deleteById(id);
    }
}