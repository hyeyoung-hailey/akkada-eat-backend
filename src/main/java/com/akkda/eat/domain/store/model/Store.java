package com.akkda.eat.domain.store.model;

import com.akkda.eat.domain.entity.BaseAggregateRoot;
import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.store.value.StoreId;
import com.akkda.eat.domain.store.value.StoreInfo;
import com.akkda.eat.domain.store.value.StoreOperatingHours;
import com.akkda.eat.domain.store.event.StoreRegisteredEvent;
import com.akkda.eat.domain.store.type.StoreStatus;
import com.akkda.eat.domain.store.type.StoreCategory;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "stores", indexes = {
    @Index(name = "idx_store_owner_id", columnList = "owner_id"),
    @Index(name = "idx_store_status", columnList = "status"),
    @Index(name = "idx_store_category", columnList = "category"),
    @Index(name = "idx_store_created_at", columnList = "created_at"),
    @Index(name = "idx_store_owner_status", columnList = "owner_id, status"),
    @Index(name = "idx_store_category_status", columnList = "category, status")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store extends BaseAggregateRoot {

    @EmbeddedId
    private StoreId storeId;
    
    @Embedded
    private StoreInfo storeInfo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status = StoreStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private List<FoodPackage> foodPackages = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private List<StoreOperatingHours> operatingHours = new ArrayList<>();

    public Store(StoreId storeId, StoreInfo storeInfo, StoreCategory category, User owner) {
        this.storeId = Objects.requireNonNull(storeId, "Store ID cannot be null");
        this.storeInfo = Objects.requireNonNull(storeInfo, "Store info cannot be null");
        this.category = Objects.requireNonNull(category, "Store category cannot be null");
        this.owner = Objects.requireNonNull(owner, "Store owner cannot be null");
        
        // 가게 등록 이벤트 발행
        addDomainEvent(new StoreRegisteredEvent(this, this.storeId.getValue(), 
                this.storeInfo.getName(), this.owner.getId().getValue()));
    }

    public void updateStore(String name, String description, String address, String zipCode,
                           BigDecimal latitude, BigDecimal longitude, String phoneNumber, String imageUrl) {
        this.storeInfo.updateInfo(name, description, address, zipCode, latitude, longitude, phoneNumber, imageUrl);
    }

    public void activate() {
        if (this.status == StoreStatus.ACTIVE) {
            throw new IllegalStateException("Store is already active");
        }
        this.status = StoreStatus.ACTIVE;
    }

    public void deactivate() {
        if (this.status == StoreStatus.INACTIVE) {
            throw new IllegalStateException("Store is already inactive");
        }
        this.status = StoreStatus.INACTIVE;
    }

    public void suspend() {
        if (this.status == StoreStatus.SUSPENDED) {
            throw new IllegalStateException("Store is already suspended");
        }
        this.status = StoreStatus.SUSPENDED;
    }

    public boolean isActive() {
        return this.status == StoreStatus.ACTIVE;
    }

    public boolean canAcceptOrders() {
        return isActive() && !foodPackages.isEmpty();
    }

    public void addFoodPackage(FoodPackage foodPackage) {
        Objects.requireNonNull(foodPackage, "Food package cannot be null");
        
        if (!isActive()) {
            throw new IllegalStateException("Cannot add food package to inactive store");
        }
        
        this.foodPackages.add(foodPackage);
        foodPackage.setStoreId(storeId.getValue());
    }

    public void removeFoodPackage(FoodPackage foodPackage) {
        Objects.requireNonNull(foodPackage, "Food package cannot be null");
        
        if (!foodPackages.contains(foodPackage)) {
            throw new IllegalArgumentException("Food package does not belong to this store");
        }
        
        this.foodPackages.remove(foodPackage);
    }

    public void addOperatingHours(StoreOperatingHours operatingHours) {
        Objects.requireNonNull(operatingHours, "Operating hours cannot be null");
        
        // 중복 요일 체크
        boolean hasDuplicateDay = this.operatingHours.stream()
                .anyMatch(existing -> existing.getDayOfWeek() == operatingHours.getDayOfWeek());
        
        if (hasDuplicateDay) {
            throw new IllegalArgumentException("Operating hours for this day already exist");
        }
        
        this.operatingHours.add(operatingHours);
        operatingHours.setStoreId(storeId.getValue());
    }

    public void removeOperatingHours(StoreOperatingHours operatingHours) {
        Objects.requireNonNull(operatingHours, "Operating hours cannot be null");
        
        if (!this.operatingHours.contains(operatingHours)) {
            throw new IllegalArgumentException("Operating hours do not belong to this store");
        }
        
        this.operatingHours.remove(operatingHours);
    }

    public boolean isOpenAt(java.time.DayOfWeek dayOfWeek, java.time.LocalTime time) {
        return operatingHours.stream()
                .anyMatch(hours -> hours.isOpenAt(dayOfWeek, time));
    }

    public StoreId getId() {
        return storeId;
    }
}
