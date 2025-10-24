package com.akkda.eat.domain.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 이벤트 처리 방식을 구분하여 라우팅하는 컴포넌트
 * 현재는 동기 처리만 지원하며, 향후 비동기 처리 확장 가능
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventRouter {
    
    private final ApplicationEventPublisher syncPublisher;
    private final EventProcessingStrategy strategy;
    
    /**
     * 도메인 이벤트를 처리 방식에 따라 라우팅합니다.
     * 
     * @param event 도메인 이벤트
     */
    public void routeEvent(DomainEvent event) {
        EventProcessingType type = strategy.getProcessingType(event);
        
        log.debug("Routing event: {} with processing type: {}", 
                event.getClass().getSimpleName(), type);
        
        switch (type) {
            case SYNCHRONOUS:
                // 현재 방식 - Spring ApplicationEventPublisher
                handleSynchronousEvent(event);
                break;
                
            case ASYNCHRONOUS:
                // EDD 방식 - 현재는 동기로 처리, 향후 Kafka 등으로 확장
                handleAsynchronousEvent(event);
                break;
                
            case HYBRID:
                // 둘 다 처리
                handleSynchronousEvent(event);
                handleAsynchronousEvent(event);
                break;
        }
    }
    
    /**
     * 동기 이벤트 처리
     * 
     * @param event 도메인 이벤트
     */
    private void handleSynchronousEvent(DomainEvent event) {
        log.debug("Processing event synchronously: {}", event.getClass().getSimpleName());
        syncPublisher.publishEvent(event);
    }
    
    /**
     * 비동기 이벤트 처리
     * 현재는 동기로 처리하지만, 향후 Kafka 등으로 확장 가능
     * 
     * @param event 도메인 이벤트
     */
    private void handleAsynchronousEvent(DomainEvent event) {
        log.debug("Processing event asynchronously (currently synchronous): {}", 
                event.getClass().getSimpleName());
        
        // TODO: 향후 Kafka 또는 다른 메시지 큐로 비동기 처리
        // 현재는 동기 처리로 대체
        syncPublisher.publishEvent(event);
        
        // 향후 구현 예시:
        // kafkaTemplate.send("domain-events", event);
    }
    
    /**
     * 여러 이벤트를 일괄 처리합니다.
     * 
     * @param events 도메인 이벤트 목록
     */
    public void routeEvents(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            routeEvent(event);
        }
    }
}
