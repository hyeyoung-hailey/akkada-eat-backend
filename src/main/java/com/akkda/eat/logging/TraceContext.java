package com.akkda.eat.logging;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * 요청 추적을 위한 컨텍스트 클래스
 * MDC(Mapped Diagnostic Context)를 활용하여 요청별 추적 ID 관리
 */
@Slf4j
public class TraceContext {
    
    private static final String TRACE_ID_KEY = "traceId";
    private static final String USER_ID_KEY = "userId";
    private static final String REQUEST_URI_KEY = "requestUri";
    private static final String REQUEST_METHOD_KEY = "requestMethod";
    
    /**
     * 새로운 추적 ID를 생성하고 MDC에 설정
     * 
     * @return 생성된 추적 ID
     */
    public static String generateTraceId() {
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put(TRACE_ID_KEY, traceId);
        return traceId;
    }
    
    /**
     * 현재 추적 ID를 반환
     * 
     * @return 현재 추적 ID
     */
    public static String getTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }
    
    /**
     * 추적 ID를 설정
     * 
     * @param traceId 설정할 추적 ID
     */
    public static void setTraceId(String traceId) {
        MDC.put(TRACE_ID_KEY, traceId);
    }
    
    /**
     * 사용자 ID를 설정
     * 
     * @param userId 사용자 ID
     */
    public static void setUserId(String userId) {
        MDC.put(USER_ID_KEY, userId);
    }
    
    /**
     * 현재 사용자 ID를 반환
     * 
     * @return 현재 사용자 ID
     */
    public static String getUserId() {
        return MDC.get(USER_ID_KEY);
    }
    
    /**
     * 요청 URI를 설정
     * 
     * @param requestUri 요청 URI
     */
    public static void setRequestUri(String requestUri) {
        MDC.put(REQUEST_URI_KEY, requestUri);
    }
    
    /**
     * 현재 요청 URI를 반환
     * 
     * @return 현재 요청 URI
     */
    public static String getRequestUri() {
        return MDC.get(REQUEST_URI_KEY);
    }
    
    /**
     * 요청 메서드를 설정
     * 
     * @param requestMethod 요청 메서드
     */
    public static void setRequestMethod(String requestMethod) {
        MDC.put(REQUEST_METHOD_KEY, requestMethod);
    }
    
    /**
     * 현재 요청 메서드를 반환
     * 
     * @return 현재 요청 메서드
     */
    public static String getRequestMethod() {
        return MDC.get(REQUEST_METHOD_KEY);
    }
    
    /**
     * 모든 MDC 컨텍스트를 초기화
     */
    public static void clear() {
        MDC.clear();
    }
    
    /**
     * 현재 컨텍스트 정보를 로그 메시지에 포함할 수 있는 형태로 반환
     * 
     * @return 컨텍스트 정보 문자열
     */
    public static String getContextInfo() {
        StringBuilder contextInfo = new StringBuilder();
        
        String traceId = getTraceId();
        if (traceId != null) {
            contextInfo.append("[TraceId: ").append(traceId).append("]");
        }
        
        String userId = getUserId();
        if (userId != null) {
            contextInfo.append(" [UserId: ").append(userId).append("]");
        }
        
        String requestUri = getRequestUri();
        if (requestUri != null) {
            contextInfo.append(" [URI: ").append(requestUri).append("]");
        }
        
        String requestMethod = getRequestMethod();
        if (requestMethod != null) {
            contextInfo.append(" [Method: ").append(requestMethod).append("]");
        }
        
        return contextInfo.toString();
    }
    
    /**
     * 로그 메시지에 컨텍스트 정보를 추가
     * 
     * @param message 원본 메시지
     * @return 컨텍스트 정보가 추가된 메시지
     */
    public static String addContextToMessage(String message) {
        String contextInfo = getContextInfo();
        if (contextInfo.isEmpty()) {
            return message;
        }
        return contextInfo + " " + message;
    }
}
