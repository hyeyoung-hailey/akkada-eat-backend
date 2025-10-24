package com.akkda.eat.api.dto.food;

import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.food.type.FoodCategory;
import com.akkda.eat.domain.food.type.PackageStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class FoodPackageResponse {
    private String id;
    private String name;
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal discountPrice;
    private Integer quantity;
    private Integer availableQuantity;
    private String imageUrl;
    private FoodCategory category;
    private PackageStatus status;
    private LocalDateTime pickupStartTime;
    private LocalDateTime pickupEndTime;
    private BigDecimal discountPercentage;
    private String storeId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FoodPackageResponse from(FoodPackage foodPackage) {
        return FoodPackageResponse.builder()
                .id(foodPackage.getId().getValue())
                .name(foodPackage.getFoodPackageInfo().getName())
                .description(foodPackage.getFoodPackageInfo().getDescription())
                .originalPrice(foodPackage.getFoodPackageInfo().getOriginalPrice())
                .discountPrice(foodPackage.getFoodPackageInfo().getDiscountPrice())
                .quantity(foodPackage.getQuantity())
                .availableQuantity(foodPackage.getAvailableQuantity())
                .imageUrl(foodPackage.getFoodPackageInfo().getImageUrl())
                .category(foodPackage.getCategory())
                .status(foodPackage.getStatus())
                .pickupStartTime(foodPackage.getFoodPackageInfo().getPickupStartTime())
                .pickupEndTime(foodPackage.getFoodPackageInfo().getPickupEndTime())
                .discountPercentage(foodPackage.getFoodPackageInfo().getDiscountPercentage())
                .storeId(foodPackage.getStoreId())
                .createdAt(foodPackage.getCreatedAt())
                .updatedAt(foodPackage.getUpdatedAt())
                .build();
    }
}
