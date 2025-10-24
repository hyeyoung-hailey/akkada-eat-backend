package com.akkda.eat.domain.food.value;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class FoodPackageInfo {
    
    private String name;
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal discountPrice;
    private String imageUrl;
    private LocalDateTime pickupStartTime;
    private LocalDateTime pickupEndTime;
    
    public FoodPackageInfo(String name, String description, BigDecimal originalPrice, BigDecimal discountPrice,
                           String imageUrl, LocalDateTime pickupStartTime, LocalDateTime pickupEndTime) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.description = description;
        this.originalPrice = Objects.requireNonNull(originalPrice, "Original price cannot be null");
        this.discountPrice = Objects.requireNonNull(discountPrice, "Discount price cannot be null");
        this.imageUrl = imageUrl;
        this.pickupStartTime = Objects.requireNonNull(pickupStartTime, "Pickup start time cannot be null");
        this.pickupEndTime = Objects.requireNonNull(pickupEndTime, "Pickup end time cannot be null");
        
        // 가격 유효성 검증
        if (originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Original price must be positive");
        }
        if (discountPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount price must be positive");
        }
        if (discountPrice.compareTo(originalPrice) > 0) {
            throw new IllegalArgumentException("Discount price cannot exceed original price");
        }
        
        // 픽업 시간 유효성 검증
        if (!pickupStartTime.isBefore(pickupEndTime)) {
            throw new IllegalArgumentException("Pickup start time must be before end time");
        }
    }
    
    public static FoodPackageInfo of(String name, String description, BigDecimal originalPrice, BigDecimal discountPrice,
                                     String imageUrl, LocalDateTime pickupStartTime, LocalDateTime pickupEndTime) {
        return new FoodPackageInfo(name, description, originalPrice, discountPrice, imageUrl, pickupStartTime, pickupEndTime);
    }
    
    public void updateInfo(String name, String description, BigDecimal originalPrice, BigDecimal discountPrice,
                          String imageUrl, LocalDateTime pickupStartTime, LocalDateTime pickupEndTime) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.description = description;
        this.originalPrice = Objects.requireNonNull(originalPrice, "Original price cannot be null");
        this.discountPrice = Objects.requireNonNull(discountPrice, "Discount price cannot be null");
        this.imageUrl = imageUrl;
        this.pickupStartTime = Objects.requireNonNull(pickupStartTime, "Pickup start time cannot be null");
        this.pickupEndTime = Objects.requireNonNull(pickupEndTime, "Pickup end time cannot be null");
        
        // 가격 유효성 검증
        if (originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Original price must be positive");
        }
        if (discountPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount price must be positive");
        }
        if (discountPrice.compareTo(originalPrice) > 0) {
            throw new IllegalArgumentException("Discount price cannot exceed original price");
        }
        
        // 픽업 시간 유효성 검증
        if (!pickupStartTime.isBefore(pickupEndTime)) {
            throw new IllegalArgumentException("Pickup start time must be before end time");
        }
    }
    
    public BigDecimal getDiscountPercentage() {
        return originalPrice.subtract(discountPrice)
                .divide(originalPrice, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
    
    public boolean isPickupTimeValid(LocalDateTime now) {
        return !now.isBefore(pickupStartTime) && !now.isAfter(pickupEndTime);
    }
}
