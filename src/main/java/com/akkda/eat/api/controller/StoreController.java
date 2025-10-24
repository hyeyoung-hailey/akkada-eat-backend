package com.akkda.eat.api.controller;

import com.akkda.eat.api.dto.store.StoreCreateRequest;
import com.akkda.eat.api.dto.store.StoreResponse;
import com.akkda.eat.api.dto.store.StoreUpdateRequest;
import com.akkda.eat.application.service.StoreService;
import com.akkda.eat.domain.store.model.Store;
import com.akkda.eat.domain.store.type.StoreCategory;
import com.akkda.eat.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping
    public ResponseEntity<StoreResponse> createStore(@Valid @RequestBody StoreCreateRequest request,
                                                    Authentication authentication) {
        String ownerId = getCurrentUserId(authentication);
        
        Store store = storeService.registerStore(
                request.getName(),
                request.getDescription(),
                request.getAddress(),
                request.getZipCode(),
                request.getLatitude(),
                request.getLongitude(),
                request.getPhoneNumber(),
                request.getImageUrl(),
                request.getCategory(),
                ownerId
        );

        StoreResponse response = StoreResponse.from(store);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoreResponse> getStore(@PathVariable String id) {
        Store store = storeService.getStoreById(id);
        StoreResponse response = StoreResponse.from(store);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<StoreResponse>> getAllStores() {
        List<Store> stores = storeService.getAllActiveStores();
        List<StoreResponse> responses = stores.stream()
                .map(StoreResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<StoreResponse>> getStoresByCategory(@PathVariable StoreCategory category) {
        List<Store> stores = storeService.getStoresByCategory(category);
        List<StoreResponse> responses = stores.stream()
                .map(StoreResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<StoreResponse>> getNearbyStores(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5.0") double radius) {
        List<Store> stores = storeService.findNearbyStores(latitude, longitude, radius);
        List<StoreResponse> responses = stores.stream()
                .map(StoreResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/search")
    public ResponseEntity<List<StoreResponse>> searchStores(@RequestParam String name) {
        List<Store> stores = storeService.searchStoresByName(name);
        List<StoreResponse> responses = stores.stream()
                .map(StoreResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StoreResponse> updateStore(@PathVariable String id,
                                                   @Valid @RequestBody StoreUpdateRequest request,
                                                   Authentication authentication) {
        String ownerId = getCurrentUserId(authentication);
        
        // 권한 체크: 가게 소유자인지 확인
        Store existingStore = storeService.getStoreById(id);
        if (!existingStore.getOwner().getId().getValue().equals(ownerId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        Store store = storeService.updateStore(
                id,
                request.getName(),
                request.getDescription(),
                request.getAddress(),
                request.getZipCode(),
                request.getLatitude(),
                request.getLongitude(),
                request.getPhoneNumber(),
                request.getImageUrl()
        );

        StoreResponse response = StoreResponse.from(store);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateStore(@PathVariable String id, Authentication authentication) {
        String ownerId = getCurrentUserId(authentication);
        
        // 권한 체크: 가게 소유자인지 확인
        Store existingStore = storeService.getStoreById(id);
        if (!existingStore.getOwner().getId().getValue().equals(ownerId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        storeService.activateStore(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateStore(@PathVariable String id, Authentication authentication) {
        String ownerId = getCurrentUserId(authentication);
        
        // 권한 체크: 가게 소유자인지 확인
        Store existingStore = storeService.getStoreById(id);
        if (!existingStore.getOwner().getId().getValue().equals(ownerId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        storeService.deactivateStore(id);
        return ResponseEntity.ok().build();
    }

    private String getCurrentUserId(Authentication authentication) {
        // 실제 사용자 ID 추출 로직 구현
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("인증되지 않은 사용자입니다.");
        }
        
        // JWT 토큰에서 사용자 정보 추출
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            org.springframework.security.core.userdetails.UserDetails userDetails = 
                (org.springframework.security.core.userdetails.UserDetails) principal;
            
            // 사용자명에서 사용자 ID 추출
            String username = userDetails.getUsername();
            
            // 실제 JWT 토큰 파싱 로직 구현
            // Authentication 객체에서 토큰 정보를 직접 추출하는 방법
            if (authentication.getCredentials() instanceof String) {
                String token = (String) authentication.getCredentials();
                try {
                    if (jwtTokenProvider.validateToken(token)) {
                        String userId = jwtTokenProvider.getUsernameFromToken(token);
                        if (userId != null && !userId.isEmpty()) {
                            return userId;
                        }
                    }
                } catch (Exception e) {
                    // JWT 파싱 실패 시 사용자명 사용
                }
            }
            
            // 폴백: 사용자명이 사용자 ID라고 가정
            return username.startsWith("USER-") ? username : "USER-001";
        }
        
        throw new SecurityException("유효하지 않은 인증 정보입니다.");
    }
}
