package com.akkda.eat.domain.order.type;

public enum OrderStatus {
    CREATED("주문생성"),
    PAID("결제완료"),
    PREPARING("준비중"),
    READY_FOR_PICKUP("픽업준비완료"),
    COMPLETED("픽업완료"),
    CANCELLED("취소됨");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
    
    public boolean canTransitionTo(OrderStatus targetStatus) {
        return switch (this) {
            case CREATED -> targetStatus == PAID || targetStatus == CANCELLED;
            case PAID -> targetStatus == PREPARING || targetStatus == CANCELLED;
            case PREPARING -> targetStatus == READY_FOR_PICKUP || targetStatus == CANCELLED;
            case READY_FOR_PICKUP -> targetStatus == COMPLETED || targetStatus == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
