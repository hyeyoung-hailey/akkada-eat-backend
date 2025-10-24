package com.akkda.eat.application.command;

import com.akkda.eat.domain.food.type.FoodCategory;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 음식 패키지 수정 명령
 * Builder 패턴을 사용하여 가독성과 유지보수성을 향상
 */
@Getter
@Builder
public class FoodPackageUpdateCommand {
    
    private final String packageId;
    private final String name;
    private final String description;
    private final BigDecimal originalPrice;
    private final BigDecimal discountPrice;
    private final Integer quantity;
    private final String imageUrl;
    private final FoodCategory category;
    private final LocalDateTime pickupStartTime;
    private final LocalDateTime pickupEndTime;
    
    /**
     * 비즈니스 규칙 검증
     */
    public void validate() {
        if (originalPrice.compareTo(discountPrice) < 0) {
            throw new IllegalArgumentException("할인 가격은 원가보다 클 수 없습니다.");
        }
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("수량은 0보다 커야 합니다.");
        }
        
        if (pickupStartTime.isAfter(pickupEndTime)) {
            throw new IllegalArgumentException("픽업 시작 시간은 종료 시간보다 빨라야 합니다.");
        }
    }
}
