package com.foodlink.inventory_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name="inventory")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Inventory {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @Column(name="food_item_id",nullable = false)
    private Long foodItemId;

    @Column(name="batch_number")
    private String batchNumber;

    @Column(nullable = false)
    private Double quantity;

    @Column(name="expiry_date")
    private LocalDate expiryDate;

    @Column(name="min_stock_level")
    private Double minStockLevel;
}
