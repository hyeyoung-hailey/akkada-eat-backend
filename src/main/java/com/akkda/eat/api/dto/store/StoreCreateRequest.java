package com.akkda.eat.api.dto.store;

import com.akkda.eat.domain.store.type.StoreCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class StoreCreateRequest {

    @NotBlank(message = "Store name is required")
    private String name;

    private String description;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Zip code is required")
    private String zipCode;

    @NotNull(message = "Latitude is required")
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    private BigDecimal longitude;

    private String phoneNumber;

    private String imageUrl;

    @NotNull(message = "Category is required")
    private StoreCategory category;

    @Builder
    public StoreCreateRequest(String name, String description, String address, String zipCode,
                             BigDecimal latitude, BigDecimal longitude, String phoneNumber,
                             String imageUrl, StoreCategory category) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.zipCode = zipCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.phoneNumber = phoneNumber;
        this.imageUrl = imageUrl;
        this.category = category;
    }
}
