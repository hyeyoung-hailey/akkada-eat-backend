package com.akkda.eat.logging;

import com.akkda.eat.security.JwtTokenProvider;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * HTTP 요청/응답 로깅을 위한 필터
 * 모든 HTTP 요청에 대해 추적 ID를 생성하고 요청/응답 정보를 로깅
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class LoggingFilter implements Filter {
    
    private final JwtTokenProvider jwtTokenProvider;
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 추적 ID 생성 및 설정
        String traceId = TraceContext.generateTraceId();
        
        // 요청 정보 설정
        TraceContext.setRequestUri(httpRequest.getRequestURI());
        TraceContext.setRequestMethod(httpRequest.getMethod());
        
        // 사용자 정보 설정 (인증된 경우)
        String userId = extractUserId(httpRequest);
        if (userId != null) {
            TraceContext.setUserId(userId);
        }
        
        long startTime = System.currentTimeMillis();
        
        // 요청 시작 로깅
        log.info("HTTP Request started: {} {} from {} - TraceId: {}", 
                httpRequest.getMethod(), 
                httpRequest.getRequestURI(), 
                getClientIpAddress(httpRequest),
                traceId);
        
        try {
            chain.doFilter(request, response);
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 응답 완료 로깅
            log.info("HTTP Request completed: {} {} - Status: {} - Time: {}ms - TraceId: {}", 
                    httpRequest.getMethod(), 
                    httpRequest.getRequestURI(),
                    httpResponse.getStatus(),
                    executionTime,
                    traceId);
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 요청 실패 로깅
            log.error("HTTP Request failed: {} {} - Time: {}ms - Error: {} - TraceId: {}", 
                    httpRequest.getMethod(), 
                    httpRequest.getRequestURI(),
                    executionTime,
                    e.getMessage(),
                    traceId,
                    e);
            
            throw e;
            
        } finally {
            // 컨텍스트 정리
            TraceContext.clear();
        }
    }
    
    /**
     * 클라이언트 IP 주소를 추출
     * 
     * @param request HTTP 요청
     * @return 클라이언트 IP 주소
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    /**
     * 요청에서 사용자 ID를 추출
     * JWT 토큰이나 세션에서 사용자 정보를 추출
     * 
     * @param request HTTP 요청
     * @return 사용자 ID (인증되지 않은 경우 null)
     */
    private String extractUserId(HttpServletRequest request) {
        // Authorization 헤더에서 JWT 토큰 추출
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            
            try {
                // JWT 토큰에서 사용자 ID 추출
                if (jwtTokenProvider.validateToken(token)) {
                    String userId = jwtTokenProvider.getUsernameFromToken(token);
                    if (userId != null && !userId.isEmpty()) {
                        return userId;
                    }
                }
            } catch (Exception e) {
                log.debug("JWT 토큰 파싱 실패: {}", e.getMessage());
            }
        }
        
        // 세션에서 사용자 ID 추출
        Object userId = request.getSession().getAttribute("userId");
        if (userId != null) {
            return userId.toString();
        }
        
        return null;
    }
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("LoggingFilter initialized");
    }
    
    @Override
    public void destroy() {
        log.info("LoggingFilter destroyed");
    }
}
