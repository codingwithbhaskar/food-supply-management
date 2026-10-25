package com.foodlink.procurement_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "procurements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Procurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Food item ID is required")
    @Column(name = "food_item_id", nullable = false)
    private Long foodItemId;

    @NotBlank(message = "Supplier name is required")
    @Column(name = "supplier_name", nullable = false)
    private String supplierName;

    @Pattern(regexp = "^[0-9]{10}$", message = "Supplier contact must be 10 digits")
    @Column(name = "supplier_contact")
    private String supplierContact;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    @Column(nullable = false)
    private Double quantity;

    @NotNull(message = "Unit price is required")
    @Positive(message = "Unit price must be greater than zero")
    @Column(name = "unit_price", nullable = false)
    private Double unitPrice;

    @Column(name = "total_cost")
    private Double totalCost;

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(name = "actual_delivery_date")
    private LocalDate actualDeliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProcurementStatus status;

    @Column(name = "approved_by")
    private String approvedBy;

    private String notes;
}