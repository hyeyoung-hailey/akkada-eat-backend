package com.akkda.eat.application.event;

import com.akkda.eat.domain.store.event.StoreRegisteredEvent;
import com.akkda.eat.domain.user.event.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventHandler {

    @EventListener
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("User registered: UserId={}, Email={}, Name={}, Role={}", 
                event.getUserId(), event.getEmail(), event.getName(), event.getRole());
        
        // 사용자 등록 시 필요한 비즈니스 로직
        // 예: 환영 이메일 발송, 기본 설정 적용, 통계 업데이트 등
    }

    @EventListener
    public void handleStoreRegistered(StoreRegisteredEvent event) {
        log.info("Store registered: StoreId={}, StoreName={}, OwnerId={}", 
                event.getStoreId(), event.getStoreName(), event.getOwnerId());
        
        // 가게 등록 시 필요한 비즈니스 로직
        // 예: 관리자 알림, 검증 프로세스 시작, 기본 설정 적용 등
    }
}
