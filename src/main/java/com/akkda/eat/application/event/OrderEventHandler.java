package com.akkda.eat.application.event;

import com.akkda.eat.domain.order.event.OrderCancelledEvent;
import com.akkda.eat.domain.order.event.OrderCompletedEvent;
import com.akkda.eat.domain.order.event.OrderConfirmedEvent;
import com.akkda.eat.domain.order.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventHandler {

    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Order created: OrderId={}, UserId={}, StoreId={}", 
                event.getOrderId(), event.getUserId(), event.getStoreId());
        
        // 여기에 주문 생성 시 필요한 비즈니스 로직을 추가할 수 있습니다
        // 예: 이메일 알림, 재고 예약, 결제 처리 등
    }

    @EventListener
    public void handleOrderConfirmed(OrderConfirmedEvent event) {
        log.info("Order confirmed: OrderId={}, UserId={}, StoreId={}", 
                event.getOrderId(), event.getUserId(), event.getStoreId());
        
        // 주문 확인 시 필요한 비즈니스 로직
        // 예: 가게에 알림, 픽업 준비 등
    }

    @EventListener
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("Order cancelled: OrderId={}, UserId={}, StoreId={}, Reason={}", 
                event.getOrderId(), event.getUserId(), event.getStoreId(), event.getReason());
        
        // 주문 취소 시 필요한 비즈니스 로직
        // 예: 재고 복구, 환불 처리, 알림 등
    }

    @EventListener
    public void handleOrderCompleted(OrderCompletedEvent event) {
        log.info("Order completed: OrderId={}, UserId={}, StoreId={}", 
                event.getOrderId(), event.getUserId(), event.getStoreId());
        
        // 주문 완료 시 필요한 비즈니스 로직
        // 예: 리뷰 요청, 포인트 적립, 통계 업데이트 등
    }
}
