package com.akkda.eat.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 애플리케이션 전체에서 사용하는 에러 코드 정의
 */
@Getter
public enum ErrorCode {
    
    // ===== 공통 에러 (1000번대) =====
    INTERNAL_SERVER_ERROR(1000, "내부 서버 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_INPUT_VALUE(1001, "입력값이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    METHOD_NOT_ALLOWED(1002, "허용되지 않은 HTTP 메서드입니다.", HttpStatus.METHOD_NOT_ALLOWED),
    HANDLE_ACCESS_DENIED(1003, "접근이 거부되었습니다.", HttpStatus.FORBIDDEN),
    UNAUTHORIZED(1004, "인증이 필요합니다.", HttpStatus.UNAUTHORIZED),
    
    // ===== 사용자 관련 에러 (2000번대) =====
    USER_NOT_FOUND(2001, "사용자를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    USER_EMAIL_DUPLICATE(2002, "이미 존재하는 이메일입니다.", HttpStatus.CONFLICT),
    USER_INVALID_PASSWORD(2003, "비밀번호가 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    USER_INACTIVE(2004, "비활성화된 사용자입니다.", HttpStatus.FORBIDDEN),
    
    // ===== 가게 관련 에러 (3000번대) =====
    STORE_NOT_FOUND(3001, "가게를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    STORE_INACTIVE(3002, "비활성화된 가게입니다.", HttpStatus.FORBIDDEN),
    STORE_OPERATION_HOURS_INVALID(3003, "운영 시간이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    
    // ===== 음식 패키지 관련 에러 (4000번대) =====
    FOOD_PACKAGE_NOT_FOUND(4001, "음식 패키지를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    FOOD_PACKAGE_SOLD_OUT(4002, "품절된 음식 패키지입니다.", HttpStatus.CONFLICT),
    FOOD_PACKAGE_EXPIRED(4003, "만료된 음식 패키지입니다.", HttpStatus.CONFLICT),
    FOOD_PACKAGE_INSUFFICIENT_QUANTITY(4004, "재고가 부족합니다.", HttpStatus.CONFLICT),
    FOOD_PACKAGE_PICKUP_TIME_INVALID(4005, "픽업 시간이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    
    // ===== 주문 관련 에러 (5000번대) =====
    ORDER_NOT_FOUND(5001, "주문을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ORDER_CANNOT_BE_CANCELLED(5002, "취소할 수 없는 주문입니다.", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_CANCELLED(5003, "이미 취소된 주문입니다.", HttpStatus.CONFLICT),
    ORDER_ALREADY_COMPLETED(5004, "이미 완료된 주문입니다.", HttpStatus.CONFLICT),
    ORDER_INVALID_STATUS(5005, "주문 상태가 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    
    // ===== 결제 관련 에러 (6000번대) =====
    PAYMENT_FAILED(6001, "결제에 실패했습니다.", HttpStatus.BAD_REQUEST),
    PAYMENT_NOT_FOUND(6002, "결제 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    PAYMENT_ALREADY_PROCESSED(6003, "이미 처리된 결제입니다.", HttpStatus.CONFLICT),
    
    // ===== 쿠폰 관련 에러 (7000번대) =====
    COUPON_NOT_FOUND(7001, "쿠폰을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    COUPON_EXPIRED(7002, "만료된 쿠폰입니다.", HttpStatus.BAD_REQUEST),
    COUPON_ALREADY_USED(7003, "이미 사용된 쿠폰입니다.", HttpStatus.CONFLICT),
    COUPON_INVALID_DISCOUNT(7004, "할인 금액이 올바르지 않습니다.", HttpStatus.BAD_REQUEST);
    
    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
    
    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
