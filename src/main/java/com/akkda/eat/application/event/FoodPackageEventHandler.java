package com.akkda.eat.application.event;

import com.akkda.eat.domain.food.event.FoodPackageExpiredEvent;
import com.akkda.eat.domain.food.event.FoodPackageSoldOutEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FoodPackageEventHandler {

    @EventListener
    public void handleFoodPackageSoldOut(FoodPackageSoldOutEvent event) {
        log.info("Food package sold out: PackageId={}, PackageName={}, StoreId={}", 
                event.getFoodPackageId(), event.getPackageName(), event.getStoreId());
        
        // 음식 패키지 품절 시 필요한 비즈니스 로직
        // 예: 대기자 목록에 알림, 유사 상품 추천 등
    }

    @EventListener
    public void handleFoodPackageExpired(FoodPackageExpiredEvent event) {
        log.info("Food package expired: PackageId={}, PackageName={}, StoreId={}", 
                event.getFoodPackageId(), event.getPackageName(), event.getStoreId());
        
        // 음식 패키지 만료 시 필요한 비즈니스 로직
        // 예: 자동 취소, 재고 정리, 통계 업데이트 등
    }
}
