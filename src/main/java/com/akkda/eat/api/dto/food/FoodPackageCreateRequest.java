package com.akkda.eat.api.dto.food;

import com.akkda.eat.domain.food.type.FoodCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class FoodPackageCreateRequest {

    @NotBlank(message = "Package name is required")
    private String name;

    private String description;

    @NotNull(message = "Original price is required")
    @Positive(message = "Original price must be positive")
    private BigDecimal originalPrice;

    @NotNull(message = "Discount price is required")
    @Positive(message = "Discount price must be positive")
    private BigDecimal discountPrice;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    private String imageUrl;

    @NotNull(message = "Category is required")
    private FoodCategory category;

    @NotNull(message = "Pickup start time is required")
    private LocalDateTime pickupStartTime;

    @NotNull(message = "Pickup end time is required")
    private LocalDateTime pickupEndTime;

    @Builder
    public FoodPackageCreateRequest(String name, String description, BigDecimal originalPrice,
                                   BigDecimal discountPrice, Integer quantity, String imageUrl,
                                   FoodCategory category, LocalDateTime pickupStartTime, LocalDateTime pickupEndTime) {
        this.name = name;
        this.description = description;
        this.originalPrice = originalPrice;
        this.discountPrice = discountPrice;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.category = category;
        this.pickupStartTime = pickupStartTime;
        this.pickupEndTime = pickupEndTime;
    }
}
