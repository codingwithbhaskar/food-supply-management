package com.foodlink.fooditemservice.service;

import com.foodlink.fooditemservice.entity.FoodItem;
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

    public Optional<FoodItem>getFoodItemById(Long id) {
        return foodItemRepository.findById(id);
    }

    public FoodItem createFoodItem(FoodItem foodItem) {
        return foodItemRepository.save(foodItem);
    }

    public FoodItem updateFoodItem(Long id ,FoodItem updatedItem) {
        return foodItemRepository.findById(id).map(existingItem ->{
            existingItem.setName(updatedItem.getName());
            existingItem.setCategory(updatedItem.getCategory());
            existingItem.setNutritionValue(updatedItem.getNutritionValue());
            existingItem.setUnit(updatedItem.getUnit());
            existingItem.setRecommendedQuantity(updatedItem.getRecommendedQuantity());
            return foodItemRepository.save(existingItem);
        }).orElse(null);
    }

    public void deleteFoodItem(Long id) {
        foodItemRepository.deleteById(id);
    }
}
