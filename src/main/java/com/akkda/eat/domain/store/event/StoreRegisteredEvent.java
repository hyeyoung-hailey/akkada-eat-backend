package com.akkda.eat.domain.store.event;

import com.akkda.eat.domain.event.DomainEvent;
import lombok.Getter;

@Getter
public class StoreRegisteredEvent extends DomainEvent {

    private final String storeId;
    private final String storeName;
    private final String ownerId;

    public StoreRegisteredEvent(Object source, String storeId, String storeName, String ownerId) {
        super(source);
        this.storeId = storeId;
        this.storeName = storeName;
        this.ownerId = ownerId;
    }
}
