package com.akkda.eat.domain.user.value;

import com.akkda.eat.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Table(name = "user_addresses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserAddress extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String detailAddress;

    @Column(nullable = false)
    private String zipCode;

    @Column
    private String description;

    @Column(nullable = false)
    private boolean isDefault = false;

    public UserAddress(String address, String detailAddress, String zipCode, String description, boolean isDefault) {
        this.address = Objects.requireNonNull(address, "Address cannot be null");
        this.detailAddress = Objects.requireNonNull(detailAddress, "Detail address cannot be null");
        this.zipCode = Objects.requireNonNull(zipCode, "Zip code cannot be null");
        this.description = description;
        this.isDefault = isDefault;
        
        // 우편번호 형식 검증 (한국 우편번호: 5자리 또는 6자리)
        if (!zipCode.matches("^\\d{5,6}$")) {
            throw new IllegalArgumentException("Invalid zip code format");
        }
    }

    public static UserAddress of(String address, String detailAddress, String zipCode, String description, boolean isDefault) {
        return new UserAddress(address, detailAddress, zipCode, description, isDefault);
    }

    public void setUserId(String userId) {
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
    }

    public void updateAddress(String address, String detailAddress, String zipCode, String description) {
        this.address = Objects.requireNonNull(address, "Address cannot be null");
        this.detailAddress = Objects.requireNonNull(detailAddress, "Detail address cannot be null");
        this.zipCode = Objects.requireNonNull(zipCode, "Zip code cannot be null");
        this.description = description;
        
        // 우편번호 형식 검증
        if (!zipCode.matches("^\\d{5,6}$")) {
            throw new IllegalArgumentException("Invalid zip code format");
        }
    }

    public void setAsDefault() {
        this.isDefault = true;
    }

    public void unsetDefault() {
        this.isDefault = false;
    }

    public String getFullAddress() {
        return address + " " + detailAddress;
    }
}
