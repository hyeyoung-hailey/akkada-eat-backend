package com.akkda.eat.domain.event;

import com.akkda.eat.domain.food.event.FoodPackageExpiredEvent;
import com.akkda.eat.domain.food.event.FoodPackageSoldOutEvent;
import com.akkda.eat.domain.order.event.OrderCancelledEvent;
import com.akkda.eat.domain.order.event.OrderCompletedEvent;
import com.akkda.eat.domain.order.event.OrderConfirmedEvent;
import com.akkda.eat.domain.order.event.OrderCreatedEvent;
import com.akkda.eat.domain.store.event.StoreRegisteredEvent;
import com.akkda.eat.domain.user.event.UserRegisteredEvent;
import org.springframework.stereotype.Component;

/**
 * 이벤트별 처리 방식 전략을 결정하는 컴포넌트
 */
@Component
public class EventProcessingStrategy {
    
    /**
     * 도메인 이벤트의 처리 방식을 결정합니다.
     * 
     * @param event 도메인 이벤트
     * @return 이벤트 처리 방식
     */
    public EventProcessingType getProcessingType(DomainEvent event) {
        // 핵심 비즈니스 이벤트 - 비동기 처리 (EDD 적용)
        if (event instanceof OrderCreatedEvent || 
            event instanceof OrderConfirmedEvent ||
            event instanceof OrderCancelledEvent ||
            event instanceof OrderCompletedEvent ||
            event instanceof FoodPackageSoldOutEvent ||
            event instanceof FoodPackageExpiredEvent) {
            return EventProcessingType.ASYNCHRONOUS;
        }
        
        // 중간 중요도 이벤트 - 혼합 처리 (선택적 EDD 적용)
        if (event instanceof UserRegisteredEvent ||
            event instanceof StoreRegisteredEvent) {
            return EventProcessingType.HYBRID;
        }
        
        // 기타 이벤트 - 동기 처리 (기존 방식 유지)
        return EventProcessingType.SYNCHRONOUS;
    }
    
    /**
     * 이벤트가 핵심 비즈니스 이벤트인지 확인합니다.
     * 
     * @param event 도메인 이벤트
     * @return 핵심 비즈니스 이벤트 여부
     */
    public boolean isCoreBusinessEvent(DomainEvent event) {
        return getProcessingType(event) == EventProcessingType.ASYNCHRONOUS;
    }
    
    /**
     * 이벤트가 EDD 처리가 필요한지 확인합니다.
     * 
     * @param event 도메인 이벤트
     * @return EDD 처리 필요 여부
     */
    public boolean requiresEDDProcessing(DomainEvent event) {
        EventProcessingType type = getProcessingType(event);
        return type == EventProcessingType.ASYNCHRONOUS || 
               type == EventProcessingType.HYBRID;
    }
}
