package com.akkda.eat.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 메서드 실행 로깅을 위한 AOP Aspect
 * 서비스 메서드의 실행 시간과 파라미터를 로깅
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {
    
    /**
     * 서비스 메서드 실행 로깅
     * com.akkda.eat.application.service 패키지의 모든 public 메서드에 적용
     */
    @Around("execution(public * com.akkda.eat.application.service.*.*(..))")
    public Object logServiceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        
        // 메서드 시작 로깅
        log.info("Service method started: {}.{} with parameters: {}", 
                className, methodName, Arrays.toString(joinPoint.getArgs()));
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 메서드 성공 로깅
            log.info("Service method completed: {}.{} executed in {}ms", 
                    className, methodName, executionTime);
            
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 메서드 실패 로깅
            log.error("Service method failed: {}.{} executed in {}ms with error: {}", 
                    className, methodName, executionTime, e.getMessage(), e);
            
            throw e;
        }
    }
    
    /**
     * 컨트롤러 메서드 실행 로깅
     * com.akkda.eat.api.controller 패키지의 모든 public 메서드에 적용
     */
    @Around("execution(public * com.akkda.eat.api.controller.*.*(..))")
    public Object logControllerMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        
        // 컨트롤러 메서드 시작 로깅
        log.info("Controller method started: {}.{} with parameters: {}", 
                className, methodName, Arrays.toString(joinPoint.getArgs()));
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 컨트롤러 메서드 성공 로깅
            log.info("Controller method completed: {}.{} executed in {}ms", 
                    className, methodName, executionTime);
            
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 컨트롤러 메서드 실패 로깅
            log.error("Controller method failed: {}.{} executed in {}ms with error: {}", 
                    className, methodName, executionTime, e.getMessage(), e);
            
            throw e;
        }
    }
    
    /**
     * 리포지토리 메서드 실행 로깅
     * com.akkda.eat.domain.*.repository 패키지의 모든 public 메서드에 적용
     */
    @Around("execution(public * com.akkda.eat.domain.*.repository.*.*(..))")
    public Object logRepositoryMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        
        // 리포지토리 메서드 시작 로깅 (DEBUG 레벨)
        log.debug("Repository method started: {}.{} with parameters: {}", 
                className, methodName, Arrays.toString(joinPoint.getArgs()));
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 리포지토리 메서드 성공 로깅 (DEBUG 레벨)
            log.debug("Repository method completed: {}.{} executed in {}ms", 
                    className, methodName, executionTime);
            
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 리포지토리 메서드 실패 로깅 (ERROR 레벨)
            log.error("Repository method failed: {}.{} executed in {}ms with error: {}", 
                    className, methodName, executionTime, e.getMessage(), e);
            
            throw e;
        }
    }
}
