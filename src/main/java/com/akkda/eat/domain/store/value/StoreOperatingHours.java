package com.akkda.eat.domain.store.value;

import com.akkda.eat.domain.entity.BaseEntity;
import com.akkda.eat.domain.store.type.DayOfWeek;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Objects;

@Entity
@Table(name = "store_operating_hours")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoreOperatingHours extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_id", nullable = false)
    private String storeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime openTime;

    @Column(nullable = false)
    private LocalTime closeTime;

    @Column(nullable = false)
    private boolean isClosed = false;

    public StoreOperatingHours(DayOfWeek dayOfWeek, LocalTime openTime, LocalTime closeTime, boolean isClosed) {
        this.dayOfWeek = Objects.requireNonNull(dayOfWeek, "Day of week cannot be null");
        this.openTime = Objects.requireNonNull(openTime, "Open time cannot be null");
        this.closeTime = Objects.requireNonNull(closeTime, "Close time cannot be null");
        this.isClosed = isClosed;
        
        // 영업시간 유효성 검증
        if (!isClosed && !openTime.isBefore(closeTime)) {
            throw new IllegalArgumentException("Open time must be before close time");
        }
    }

    public static StoreOperatingHours of(DayOfWeek dayOfWeek, LocalTime openTime, LocalTime closeTime, boolean isClosed) {
        return new StoreOperatingHours(dayOfWeek, openTime, closeTime, isClosed);
    }

    public static StoreOperatingHours closed(DayOfWeek dayOfWeek) {
        return new StoreOperatingHours(dayOfWeek, LocalTime.MIDNIGHT, LocalTime.MIDNIGHT, true);
    }

    public void setStoreId(String storeId) {
        this.storeId = Objects.requireNonNull(storeId, "Store ID cannot be null");
    }

    public void updateHours(LocalTime openTime, LocalTime closeTime, boolean isClosed) {
        this.openTime = Objects.requireNonNull(openTime, "Open time cannot be null");
        this.closeTime = Objects.requireNonNull(closeTime, "Close time cannot be null");
        this.isClosed = isClosed;
        
        // 영업시간 유효성 검증
        if (!isClosed && !openTime.isBefore(closeTime)) {
            throw new IllegalArgumentException("Open time must be before close time");
        }
    }

    public boolean isOpenAt(java.time.DayOfWeek dayOfWeek, LocalTime time) {
        if (this.dayOfWeek.name() != dayOfWeek.name() || isClosed) {
            return false;
        }
        return !time.isBefore(openTime) && !time.isAfter(closeTime);
    }

    public boolean isOpenAt(LocalTime time) {
        if (isClosed) {
            return false;
        }
        return !time.isBefore(openTime) && !time.isAfter(closeTime);
    }

    public String getOperatingHoursString() {
        if (isClosed) {
            return "휴무";
        }
        return openTime.toString() + " - " + closeTime.toString();
    }
}
