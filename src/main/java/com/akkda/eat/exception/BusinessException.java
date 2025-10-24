package com.akkda.eat.exception;

import lombok.Getter;

/**
 * 비즈니스 로직에서 발생하는 예외를 위한 커스텀 예외 클래스
 */
@Getter
public class BusinessException extends RuntimeException {
    
    private final ErrorCode errorCode;
    private final String additionalMessage;
    
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.additionalMessage = null;
    }
    
    public BusinessException(ErrorCode errorCode, String additionalMessage) {
        super(errorCode.getMessage() + (additionalMessage != null ? " " + additionalMessage : ""));
        this.errorCode = errorCode;
        this.additionalMessage = additionalMessage;
    }
    
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.additionalMessage = null;
    }
    
    public BusinessException(ErrorCode errorCode, String additionalMessage, Throwable cause) {
        super(errorCode.getMessage() + (additionalMessage != null ? " " + additionalMessage : ""), cause);
        this.errorCode = errorCode;
        this.additionalMessage = additionalMessage;
    }
    
    /**
     * ErrorCode만으로 BusinessException을 생성하는 정적 팩토리 메서드
     */
    public static BusinessException of(ErrorCode errorCode) {
        return new BusinessException(errorCode);
    }
    
    /**
     * ErrorCode와 추가 메시지로 BusinessException을 생성하는 정적 팩토리 메서드
     */
    public static BusinessException of(ErrorCode errorCode, String additionalMessage) {
        return new BusinessException(errorCode, additionalMessage);
    }
    
    /**
     * ErrorCode와 원인 예외로 BusinessException을 생성하는 정적 팩토리 메서드
     */
    public static BusinessException of(ErrorCode errorCode, Throwable cause) {
        return new BusinessException(errorCode, cause);
    }
}
