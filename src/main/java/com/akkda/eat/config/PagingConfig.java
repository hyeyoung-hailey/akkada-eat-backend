package com.akkda.eat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * 페이징 설정
 * 대용량 데이터 처리를 위한 페이징 기본값 설정
 */
@Configuration
public class PagingConfig {

    /**
     * 기본 페이징 설정
     * 페이지 크기: 20, 정렬: 생성일시 내림차순
     */
    @Bean
    public Pageable defaultPageable() {
        return PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    /**
     * 큰 페이지 크기 설정
     * 페이지 크기: 50, 정렬: 생성일시 내림차순
     */
    @Bean
    public Pageable largePageable() {
        return PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    /**
     * 작은 페이지 크기 설정
     * 페이지 크기: 10, 정렬: 생성일시 내림차순
     */
    @Bean
    public Pageable smallPageable() {
        return PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
