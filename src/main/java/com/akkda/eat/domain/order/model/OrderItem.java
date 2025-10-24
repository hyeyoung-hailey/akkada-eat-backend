package com.akkda.eat.domain.order.model;

import com.akkda.eat.domain.entity.BaseEntity;
import com.akkda.eat.domain.food.model.FoodPackage;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "order_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_package_id", nullable = false)
    private FoodPackage foodPackage;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Builder
    public OrderItem(FoodPackage foodPackage, Integer quantity, BigDecimal unitPrice) {
        this.foodPackage = Objects.requireNonNull(foodPackage, "Food package cannot be null");
        this.quantity = Objects.requireNonNull(quantity, "Quantity cannot be null");
        this.unitPrice = Objects.requireNonNull(unitPrice, "Unit price cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
        
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void setOrderId(String orderId) {
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
    }

    public void updateQuantity(Integer quantity) {
        Objects.requireNonNull(quantity, "Quantity cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        this.quantity = quantity;
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
