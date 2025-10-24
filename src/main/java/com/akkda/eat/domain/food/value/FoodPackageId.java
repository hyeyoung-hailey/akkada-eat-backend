package com.akkda.eat.domain.food.value;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.UUID;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class FoodPackageId {
    
    private String value;
    
    private FoodPackageId(String value) {
        this.value = Objects.requireNonNull(value, "Food package ID value cannot be null");
    }
    
    public static FoodPackageId generate() {
        return new FoodPackageId("FPK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
    
    public static FoodPackageId of(String value) {
        return new FoodPackageId(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
