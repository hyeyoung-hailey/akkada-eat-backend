package com.akkda.eat.domain.store.value;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class StoreInfo {
    
    private String name;
    private String description;
    private String address;
    private String zipCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String phoneNumber;
    private String imageUrl;
    
    public StoreInfo(String name, String description, String address, String zipCode,
                     BigDecimal latitude, BigDecimal longitude, String phoneNumber, String imageUrl) {
        this.name = Objects.requireNonNull(name, "Store name cannot be null");
        this.description = description;
        this.address = Objects.requireNonNull(address, "Address cannot be null");
        this.zipCode = Objects.requireNonNull(zipCode, "Zip code cannot be null");
        this.latitude = Objects.requireNonNull(latitude, "Latitude cannot be null");
        this.longitude = Objects.requireNonNull(longitude, "Longitude cannot be null");
        this.phoneNumber = phoneNumber;
        this.imageUrl = imageUrl;
        
        // 좌표 유효성 검증
        if (latitude.compareTo(BigDecimal.valueOf(-90)) < 0 || latitude.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude.compareTo(BigDecimal.valueOf(-180)) < 0 || longitude.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        
        // 우편번호 형식 검증
        if (!zipCode.matches("^\\d{5,6}$")) {
            throw new IllegalArgumentException("Invalid zip code format");
        }
    }
    
    public static StoreInfo of(String name, String description, String address, String zipCode,
                              BigDecimal latitude, BigDecimal longitude, String phoneNumber, String imageUrl) {
        return new StoreInfo(name, description, address, zipCode, latitude, longitude, phoneNumber, imageUrl);
    }
    
    public void updateInfo(String name, String description, String address, String zipCode,
                          BigDecimal latitude, BigDecimal longitude, String phoneNumber, String imageUrl) {
        this.name = Objects.requireNonNull(name, "Store name cannot be null");
        this.description = description;
        this.address = Objects.requireNonNull(address, "Address cannot be null");
        this.zipCode = Objects.requireNonNull(zipCode, "Zip code cannot be null");
        this.latitude = Objects.requireNonNull(latitude, "Latitude cannot be null");
        this.longitude = Objects.requireNonNull(longitude, "Longitude cannot be null");
        this.phoneNumber = phoneNumber;
        this.imageUrl = imageUrl;
        
        // 좌표 유효성 검증
        if (latitude.compareTo(BigDecimal.valueOf(-90)) < 0 || latitude.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude.compareTo(BigDecimal.valueOf(-180)) < 0 || longitude.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        
        // 우편번호 형식 검증
        if (!zipCode.matches("^\\d{5,6}$")) {
            throw new IllegalArgumentException("Invalid zip code format");
        }
    }
}
