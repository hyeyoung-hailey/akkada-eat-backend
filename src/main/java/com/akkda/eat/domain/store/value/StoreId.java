package com.akkda.eat.domain.store.value;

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
public class StoreId {
    
    private String value;
    
    private StoreId(String value) {
        this.value = Objects.requireNonNull(value, "Store ID value cannot be null");
    }
    
    public static StoreId generate() {
        return new StoreId("STR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
    
    public static StoreId of(String value) {
        return new StoreId(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
