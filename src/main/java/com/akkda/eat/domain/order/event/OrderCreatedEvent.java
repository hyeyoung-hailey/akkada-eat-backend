package com.akkda.eat.domain.order.event;

import com.akkda.eat.domain.event.DomainEvent;
import lombok.Getter;

@Getter
public class OrderCreatedEvent extends DomainEvent {

    private final String orderId;
    private final String userId;
    private final Long storeId;

    public OrderCreatedEvent(Object source, String orderId, String userId, Long storeId) {
        super(source);
        this.orderId = orderId;
        this.userId = userId;
        this.storeId = storeId;
    }
}
