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
public class FoodItemId {
    
    private String value;
    
    private FoodItemId(String value) {
        this.value = Objects.requireNonNull(value, "Food item ID value cannot be null");
    }
    
    public static FoodItemId generate() {
        return new FoodItemId("FIT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
    
    public static FoodItemId of(String value) {
        return new FoodItemId(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
