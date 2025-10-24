package com.akkda.eat.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 로깅 설정을 담당하는 Configuration 클래스
 */
@Configuration
public class LoggingConfig {
    
    /**
     * 애플리케이션 로그를 위한 Logger 설정
     */
    @Bean
    public Logger applicationLogger() {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        
        // 애플리케이션 로그용 Logger
        Logger applicationLogger = loggerContext.getLogger("com.akkda.eat");
        applicationLogger.setLevel(Level.INFO);
        applicationLogger.setAdditive(false);
        
        // 파일 앱ender 설정
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(loggerContext);
        fileAppender.setName("APPLICATION_FILE");
        fileAppender.setFile("logs/application.log");
        
        // 롤링 정책 설정 (일별 롤링)
        TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(loggerContext);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.setFileNamePattern("logs/application.%d{yyyy-MM-dd}.log");
        rollingPolicy.setMaxHistory(30); // 30일 보관
        rollingPolicy.start();
        
        // 패턴 인코더 설정
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n");
        encoder.start();
        
        fileAppender.setRollingPolicy(rollingPolicy);
        fileAppender.setEncoder(encoder);
        fileAppender.start();
        
        applicationLogger.addAppender(fileAppender);
        
        return applicationLogger;
    }
    
    /**
     * API 요청/응답 로그를 위한 Logger 설정
     */
    @Bean
    public Logger apiLogger() {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        
        // API 로그용 Logger
        Logger apiLogger = loggerContext.getLogger("com.akkda.eat.api");
        apiLogger.setLevel(Level.INFO);
        apiLogger.setAdditive(false);
        
        // 파일 앱ender 설정
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(loggerContext);
        fileAppender.setName("API_FILE");
        fileAppender.setFile("logs/api.log");
        
        // 롤링 정책 설정 (일별 롤링)
        TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(loggerContext);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.setFileNamePattern("logs/api.%d{yyyy-MM-dd}.log");
        rollingPolicy.setMaxHistory(30); // 30일 보관
        rollingPolicy.start();
        
        // 패턴 인코더 설정 (API 전용 패턴)
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n");
        encoder.start();
        
        fileAppender.setRollingPolicy(rollingPolicy);
        fileAppender.setEncoder(encoder);
        fileAppender.start();
        
        apiLogger.addAppender(fileAppender);
        
        return apiLogger;
    }
    
    /**
     * 에러 로그를 위한 Logger 설정
     */
    @Bean
    public Logger errorLogger() {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        
        // 에러 로그용 Logger
        Logger errorLogger = loggerContext.getLogger("com.akkda.eat.error");
        errorLogger.setLevel(Level.ERROR);
        errorLogger.setAdditive(false);
        
        // 파일 앱ender 설정
        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        fileAppender.setContext(loggerContext);
        fileAppender.setName("ERROR_FILE");
        fileAppender.setFile("logs/error.log");
        
        // 롤링 정책 설정 (일별 롤링)
        TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setContext(loggerContext);
        rollingPolicy.setParent(fileAppender);
        rollingPolicy.setFileNamePattern("logs/error.%d{yyyy-MM-dd}.log");
        rollingPolicy.setMaxHistory(90); // 90일 보관 (에러는 더 오래 보관)
        rollingPolicy.start();
        
        // 패턴 인코더 설정
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n");
        encoder.start();
        
        fileAppender.setRollingPolicy(rollingPolicy);
        fileAppender.setEncoder(encoder);
        fileAppender.start();
        
        errorLogger.addAppender(fileAppender);
        
        return errorLogger;
    }
}
