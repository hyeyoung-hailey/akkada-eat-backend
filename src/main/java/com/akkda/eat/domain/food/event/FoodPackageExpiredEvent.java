package com.akkda.eat.domain.food.event;

import com.akkda.eat.domain.event.DomainEvent;
import lombok.Getter;

@Getter
public class FoodPackageExpiredEvent extends DomainEvent {

    private final String foodPackageId;
    private final String packageName;
    private final String storeId;

    public FoodPackageExpiredEvent(Object source, String foodPackageId, String packageName, String storeId) {
        super(source);
        this.foodPackageId = foodPackageId;
        this.packageName = packageName;
        this.storeId = storeId;
    }
}
