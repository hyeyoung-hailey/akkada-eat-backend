package com.akkda.eat.domain.order.value;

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
public class OrderId {
    
    private String value;
    
    private OrderId(String value) {
        this.value = Objects.requireNonNull(value, "Order ID value cannot be null");
    }
    
    public static OrderId generate() {
        return new OrderId("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
    
    public static OrderId of(String value) {
        return new OrderId(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
