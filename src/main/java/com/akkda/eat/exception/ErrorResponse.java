package com.akkda.eat.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API 에러 응답을 위한 표준 응답 클래스
 */
@Getter
@Builder
public class ErrorResponse {
    
    private final int code;
    private final String message;
    private final String path;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime timestamp;
    
    private final List<FieldError> errors;
    
    /**
     * 필드 에러 정보를 담는 내부 클래스
     */
    @Getter
    @Builder
    public static class FieldError {
        private final String field;
        private final String value;
        private final String reason;
    }
    
    /**
     * ErrorCode를 사용하여 ErrorResponse를 생성하는 정적 팩토리 메서드
     */
    public static ErrorResponse of(ErrorCode errorCode, String path) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * ErrorCode와 추가 메시지를 사용하여 ErrorResponse를 생성하는 정적 팩토리 메서드
     */
    public static ErrorResponse of(ErrorCode errorCode, String path, String additionalMessage) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage() + " " + additionalMessage)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * 필드 에러들과 함께 ErrorResponse를 생성하는 정적 팩토리 메서드
     */
    public static ErrorResponse of(ErrorCode errorCode, String path, List<FieldError> errors) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .path(path)
                .timestamp(LocalDateTime.now())
                .errors(errors)
                .build();
    }
}
