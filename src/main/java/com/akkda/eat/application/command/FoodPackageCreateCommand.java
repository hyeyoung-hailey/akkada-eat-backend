package com.akkda.eat.application.command;

import com.akkda.eat.domain.food.type.FoodCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 음식 패키지 생성 명령
 * Builder 패턴을 사용하여 가독성과 유지보수성을 향상
 */
@Getter
@Builder
public class FoodPackageCreateCommand {
    
    @NotBlank(message = "음식 패키지 이름은 필수입니다")
    private final String name;
    
    @NotBlank(message = "음식 패키지 설명은 필수입니다")
    private final String description;
    
    @NotNull(message = "원가는 필수입니다")
    @DecimalMin(value = "0.0", inclusive = false, message = "원가는 0보다 커야 합니다")
    private final BigDecimal originalPrice;
    
    @NotNull(message = "할인 가격은 필수입니다")
    @DecimalMin(value = "0.0", inclusive = false, message = "할인 가격은 0보다 커야 합니다")
    private final BigDecimal discountPrice;
    
    @NotNull(message = "수량은 필수입니다")
    @Positive(message = "수량은 양수여야 합니다")
    private final Integer quantity;
    
    private final String imageUrl;
    
    @NotNull(message = "카테고리는 필수입니다")
    private final FoodCategory category;
    
    @NotNull(message = "픽업 시작 시간은 필수입니다")
    private final LocalDateTime pickupStartTime;
    
    @NotNull(message = "픽업 종료 시간은 필수입니다")
    private final LocalDateTime pickupEndTime;
    
    @NotBlank(message = "가게 ID는 필수입니다")
    private final String storeId;
    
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
