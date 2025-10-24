package com.akkda.eat.domain.user.value;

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
public class UserId {
    
    private String value;
    
    private UserId(String value) {
        this.value = Objects.requireNonNull(value, "User ID value cannot be null");
    }
    
    public static UserId generate() {
        return new UserId("USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
    
    public static UserId of(String value) {
        return new UserId(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
