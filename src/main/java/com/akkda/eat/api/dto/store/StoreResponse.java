package com.akkda.eat.api.dto.store;

import com.akkda.eat.domain.store.model.Store;
import com.akkda.eat.domain.store.type.StoreCategory;
import com.akkda.eat.domain.store.type.StoreStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class StoreResponse {
    private String id;
    private String name;
    private String description;
    private String address;
    private String zipCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String phoneNumber;
    private String imageUrl;
    private StoreStatus status;
    private StoreCategory category;
    private String ownerId;
    private String ownerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static StoreResponse from(Store store) {
        return StoreResponse.builder()
                .id(store.getId().getValue())
                .name(store.getStoreInfo().getName())
                .description(store.getStoreInfo().getDescription())
                .address(store.getStoreInfo().getAddress())
                .zipCode(store.getStoreInfo().getZipCode())
                .latitude(store.getStoreInfo().getLatitude())
                .longitude(store.getStoreInfo().getLongitude())
                .phoneNumber(store.getStoreInfo().getPhoneNumber())
                .imageUrl(store.getStoreInfo().getImageUrl())
                .status(store.getStatus())
                .category(store.getCategory())
                .ownerId(store.getOwner().getId().getValue())
                .ownerName(store.getOwner().getUserInfo().getName())
                .createdAt(store.getCreatedAt())
                .updatedAt(store.getUpdatedAt())
                .build();
    }
}
