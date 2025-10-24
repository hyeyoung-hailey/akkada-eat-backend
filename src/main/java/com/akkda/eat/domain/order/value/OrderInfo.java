package com.akkda.eat.domain.order.value;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class OrderInfo {
    
    private String pickupAddress;
    private String pickupInstructions;
    private String notes;
    
    public OrderInfo(String pickupAddress, String pickupInstructions, String notes) {
        this.pickupAddress = Objects.requireNonNull(pickupAddress, "Pickup address cannot be null");
        this.pickupInstructions = pickupInstructions;
        this.notes = notes;
    }
    
    public static OrderInfo of(String pickupAddress, String pickupInstructions, String notes) {
        return new OrderInfo(pickupAddress, pickupInstructions, notes);
    }
}
