package com.foodlink.fooditemservice.repository;

import com.foodlink.fooditemservice.entity.FoodCategory;
import com.foodlink.fooditemservice.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    List<FoodItem> findByIsActiveTrue();

    List<FoodItem> findByCategory(FoodCategory category);

    boolean existsByNameIgnoreCase(String name);

    /** Same check as above but ignoring one row, so an update can keep its own name. */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}