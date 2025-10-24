package com.akkda.eat.domain.food.model;

import com.akkda.eat.domain.entity.BaseAggregateRoot;
import com.akkda.eat.domain.food.value.FoodPackageId;
import com.akkda.eat.domain.food.value.FoodPackageInfo;
import com.akkda.eat.domain.food.event.FoodPackageSoldOutEvent;
import com.akkda.eat.domain.food.event.FoodPackageExpiredEvent;
import com.akkda.eat.domain.food.type.FoodCategory;
import com.akkda.eat.domain.food.type.PackageStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "food_packages", indexes = {
    @Index(name = "idx_food_package_store_id", columnList = "store_id"),
    @Index(name = "idx_food_package_status", columnList = "status"),
    @Index(name = "idx_food_package_category", columnList = "category"),
    @Index(name = "idx_food_package_created_at", columnList = "created_at"),
    @Index(name = "idx_food_package_store_status", columnList = "store_id, status"),
    @Index(name = "idx_food_package_category_status", columnList = "category, status")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FoodPackage extends BaseAggregateRoot {

    @EmbeddedId
    private FoodPackageId foodPackageId;
    
    @Embedded
    private FoodPackageInfo foodPackageInfo;

    @Column(name = "store_id", nullable = false)
    private String storeId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer availableQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FoodCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageStatus status = PackageStatus.AVAILABLE;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "food_package_id")
    private List<FoodItem> foodItems = new ArrayList<>();

    public FoodPackage(FoodPackageId foodPackageId, FoodPackageInfo foodPackageInfo, String storeId,
                       Integer quantity, FoodCategory category) {
        this.foodPackageId = Objects.requireNonNull(foodPackageId, "Food package ID cannot be null");
        this.foodPackageInfo = Objects.requireNonNull(foodPackageInfo, "Food package info cannot be null");
        this.storeId = Objects.requireNonNull(storeId, "Store ID cannot be null");
        this.quantity = Objects.requireNonNull(quantity, "Quantity cannot be null");
        this.category = Objects.requireNonNull(category, "Category cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        this.availableQuantity = quantity;
    }

    public void setStoreId(String storeId) {
        this.storeId = Objects.requireNonNull(storeId, "Store ID cannot be null");
    }

    public void updatePackage(String name, String description, BigDecimal originalPrice, BigDecimal discountPrice,
                             Integer quantity, String imageUrl, FoodCategory category,
                             LocalDateTime pickupStartTime, LocalDateTime pickupEndTime) {
        this.foodPackageInfo.updateInfo(name, description, originalPrice, discountPrice, 
                imageUrl, pickupStartTime, pickupEndTime);
        
        Objects.requireNonNull(quantity, "Quantity cannot be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        this.quantity = quantity;
        this.category = Objects.requireNonNull(category, "Category cannot be null");
        
        // 재고 조정
        int quantityDifference = quantity - this.quantity;
        this.availableQuantity = Math.max(0, this.availableQuantity + quantityDifference);
        
        // 재고가 0이면 품절 처리
        if (this.availableQuantity == 0) {
            this.status = PackageStatus.SOLD_OUT;
        }
    }

    public void reserve(Integer quantity) {
        Objects.requireNonNull(quantity, "Quantity cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        if (this.availableQuantity < quantity) {
            throw new IllegalArgumentException("Not enough available quantity");
        }
        
        if (this.status != PackageStatus.AVAILABLE) {
            throw new IllegalStateException("Cannot reserve from non-available package");
        }
        
        this.availableQuantity -= quantity;
        
        if (this.availableQuantity == 0) {
            this.status = PackageStatus.SOLD_OUT;
            // 품절 이벤트 발행
            addDomainEvent(new FoodPackageSoldOutEvent(this, this.foodPackageId.getValue(), 
                    this.foodPackageInfo.getName(), this.storeId));
        }
    }

    public void cancelReservation(Integer quantity) {
        Objects.requireNonNull(quantity, "Quantity cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        this.availableQuantity += quantity;
        
        // 최대 재고량을 초과하지 않도록 제한
        if (this.availableQuantity > this.quantity) {
            this.availableQuantity = this.quantity;
        }
        
        if (this.status == PackageStatus.SOLD_OUT && this.availableQuantity > 0) {
            this.status = PackageStatus.AVAILABLE;
        }
    }

    public void markAsSoldOut() {
        if (this.status == PackageStatus.SOLD_OUT) {
            throw new IllegalStateException("Package is already sold out");
        }
        
        this.status = PackageStatus.SOLD_OUT;
        this.availableQuantity = 0;
    }

    public void markAsExpired() {
        if (this.status == PackageStatus.EXPIRED) {
            throw new IllegalStateException("Package is already expired");
        }
        
        this.status = PackageStatus.EXPIRED;
        
        // 만료 이벤트 발행
        addDomainEvent(new FoodPackageExpiredEvent(this, this.foodPackageId.getValue(), 
                this.foodPackageInfo.getName(), this.storeId));
    }

    public boolean isAvailable() {
        return this.status == PackageStatus.AVAILABLE && this.availableQuantity > 0;
    }

    public boolean isPickupTimeValid() {
        return this.foodPackageInfo.isPickupTimeValid(LocalDateTime.now());
    }

    public boolean canBeReserved(Integer quantity) {
        return isAvailable() && isPickupTimeValid() && this.availableQuantity >= quantity;
    }

    public void addFoodItem(FoodItem foodItem) {
        Objects.requireNonNull(foodItem, "Food item cannot be null");
        
        this.foodItems.add(foodItem);
        foodItem.setFoodPackageId(foodPackageId.getValue());
    }

    public void removeFoodItem(FoodItem foodItem) {
        Objects.requireNonNull(foodItem, "Food item cannot be null");
        
        if (!foodItems.contains(foodItem)) {
            throw new IllegalArgumentException("Food item does not belong to this package");
        }
        
        this.foodItems.remove(foodItem);
    }

    public FoodPackageId getId() {
        return foodPackageId;
    }
}
