package com.akkda.eat.domain.food.model;

import com.akkda.eat.domain.entity.BaseEntity;
import com.akkda.eat.domain.food.value.FoodItemId;
import com.akkda.eat.domain.food.type.FoodType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Table(name = "food_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FoodItem extends BaseEntity {

    @EmbeddedId
    private FoodItemId foodItemId;

    @Column(name = "food_package_id", nullable = false)
    private String foodPackageId;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private String imageUrl;

    @Column
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FoodType type;

    public FoodItem(FoodItemId foodItemId, String name, String description, String imageUrl, Integer quantity, FoodType type) {
        this.foodItemId = Objects.requireNonNull(foodItemId, "Food item ID cannot be null");
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.description = description;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
        this.type = Objects.requireNonNull(type, "Food type cannot be null");
        
        if (quantity != null && quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }

    public static FoodItem of(String name, String description, String imageUrl, Integer quantity, FoodType type) {
        return new FoodItem(FoodItemId.generate(), name, description, imageUrl, quantity, type);
    }

    public void setFoodPackageId(String foodPackageId) {
        this.foodPackageId = Objects.requireNonNull(foodPackageId, "Food package ID cannot be null");
    }

    public void updateItem(String name, String description, String imageUrl, Integer quantity, FoodType type) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.description = description;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
        this.type = Objects.requireNonNull(type, "Food type cannot be null");
        
        if (quantity != null && quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }

    public boolean hasQuantity() {
        return quantity != null && quantity > 0;
    }
}
