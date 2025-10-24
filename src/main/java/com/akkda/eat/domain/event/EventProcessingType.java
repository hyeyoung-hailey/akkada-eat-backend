package com.akkda.eat.domain.event;

/**
 * 이벤트 처리 방식 타입
 */
public enum EventProcessingType {
    /**
     * 동기 처리 - Spring ApplicationEventPublisher 사용 (현재 방식)
     */
    SYNCHRONOUS,
    
    /**
     * 비동기 처리 - Kafka 등 메시지 큐 사용 (EDD 방식)
     */
    ASYNCHRONOUS,
    
    /**
     * 혼합 처리 - 동기와 비동기 모두 처리
     */
    HYBRID
}
