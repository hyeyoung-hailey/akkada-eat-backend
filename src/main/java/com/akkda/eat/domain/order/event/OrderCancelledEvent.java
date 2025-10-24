package com.akkda.eat.domain.order.event;

import com.akkda.eat.domain.event.DomainEvent;
import lombok.Getter;

@Getter
public class OrderCancelledEvent extends DomainEvent {

    private final String orderId;
    private final String userId;
    private final Long storeId;
    private final String reason;

    public OrderCancelledEvent(Object source, String orderId, String userId, Long storeId, String reason) {
        super(source);
        this.orderId = orderId;
        this.userId = userId;
        this.storeId = storeId;
        this.reason = reason;
    }
}
