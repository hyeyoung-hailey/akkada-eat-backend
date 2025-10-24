package com.akkda.eat.api.controller;

import com.akkda.eat.api.dto.food.FoodPackageCreateRequest;
import com.akkda.eat.api.dto.food.FoodPackageResponse;
import com.akkda.eat.api.dto.food.FoodPackageUpdateRequest;
import com.akkda.eat.application.command.FoodPackageCreateCommand;
import com.akkda.eat.application.command.FoodPackageUpdateCommand;
import com.akkda.eat.application.service.FoodPackageService;
import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.food.type.FoodCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/food-packages")
@RequiredArgsConstructor
public class FoodPackageController {

    private final FoodPackageService foodPackageService;

    @PostMapping
    public ResponseEntity<FoodPackageResponse> createFoodPackage(@RequestBody FoodPackageCreateRequest request,
                                                               Authentication authentication) {
        String storeId = getCurrentStoreId(authentication);
        
        FoodPackageCreateCommand command = FoodPackageCreateCommand.builder()
                .name(request.getName())
                .description(request.getDescription())
                .originalPrice(request.getOriginalPrice())
                .discountPrice(request.getDiscountPrice())
                .quantity(request.getQuantity())
                .imageUrl(request.getImageUrl())
                .category(request.getCategory())
                .pickupStartTime(request.getPickupStartTime())
                .pickupEndTime(request.getPickupEndTime())
                .storeId(storeId)
                .build();
        
        // Command 검증 (Bean Validation + 비즈니스 규칙)
        command.validate();
        
        FoodPackage foodPackage = foodPackageService.createFoodPackage(command);
        FoodPackageResponse response = FoodPackageResponse.from(foodPackage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodPackageResponse> getFoodPackage(@PathVariable String id) {
        FoodPackage foodPackage = foodPackageService.getFoodPackageById(id);
        FoodPackageResponse response = FoodPackageResponse.from(foodPackage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<FoodPackageResponse>> getFoodPackagesByStore(@PathVariable String storeId) {
        List<FoodPackage> foodPackages = foodPackageService.getFoodPackagesByStore(storeId);
        List<FoodPackageResponse> responses = foodPackages.stream()
                .map(FoodPackageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/store/{storeId}/paged")
    public ResponseEntity<Page<FoodPackageResponse>> getFoodPackagesByStorePaged(
            @PathVariable String storeId,
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        Page<FoodPackage> foodPackages = foodPackageService.getFoodPackagesByStore(storeId, pageable);
        Page<FoodPackageResponse> responses = foodPackages.map(FoodPackageResponse::from);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/store/{storeId}/available")
    public ResponseEntity<List<FoodPackageResponse>> getAvailableFoodPackagesByStore(@PathVariable String storeId) {
        List<FoodPackage> foodPackages = foodPackageService.getAvailableFoodPackagesByStore(storeId);
        List<FoodPackageResponse> responses = foodPackages.stream()
                .map(FoodPackageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/store/{storeId}/available/paged")
    public ResponseEntity<Page<FoodPackageResponse>> getAvailableFoodPackagesByStorePaged(
            @PathVariable String storeId,
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        Page<FoodPackage> foodPackages = foodPackageService.getAvailableFoodPackagesByStore(storeId, pageable);
        Page<FoodPackageResponse> responses = foodPackages.map(FoodPackageResponse::from);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/available")
    public ResponseEntity<List<FoodPackageResponse>> getAvailableFoodPackages() {
        List<FoodPackage> foodPackages = foodPackageService.getAvailableFoodPackagesForPickup();
        List<FoodPackageResponse> responses = foodPackages.stream()
                .map(FoodPackageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/available/paged")
    public ResponseEntity<Page<FoodPackageResponse>> getAvailableFoodPackagesPaged(
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        Page<FoodPackage> foodPackages = foodPackageService.getAvailableFoodPackagesForPickup(pageable);
        Page<FoodPackageResponse> responses = foodPackages.map(FoodPackageResponse::from);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<FoodPackageResponse>> getNearbyAvailablePackages(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5.0") double radius) {
        List<FoodPackage> foodPackages = foodPackageService.findNearbyAvailablePackages(latitude, longitude, radius);
        List<FoodPackageResponse> responses = foodPackages.stream()
                .map(FoodPackageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/nearby/category/{category}")
    public ResponseEntity<List<FoodPackageResponse>> getNearbyAvailablePackagesByCategory(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5.0") double radius,
            @PathVariable FoodCategory category) {
        List<FoodPackage> foodPackages = foodPackageService.findNearbyAvailablePackagesByCategory(
                latitude, longitude, radius, category);
        List<FoodPackageResponse> responses = foodPackages.stream()
                .map(FoodPackageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/max-price/{maxPrice}")
    public ResponseEntity<List<FoodPackageResponse>> getAvailableFoodPackagesByMaxPrice(@PathVariable BigDecimal maxPrice) {
        List<FoodPackage> foodPackages = foodPackageService.getAvailableFoodPackagesByMaxPrice(maxPrice);
        List<FoodPackageResponse> responses = foodPackages.stream()
                .map(FoodPackageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/max-price/{maxPrice}/paged")
    public ResponseEntity<Page<FoodPackageResponse>> getAvailableFoodPackagesByMaxPricePaged(
            @PathVariable BigDecimal maxPrice,
            @PageableDefault(size = 20, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        Page<FoodPackage> foodPackages = foodPackageService.getAvailableFoodPackagesByMaxPrice(maxPrice, pageable);
        Page<FoodPackageResponse> responses = foodPackages.map(FoodPackageResponse::from);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoodPackageResponse> updateFoodPackage(@PathVariable String id,
                                                               @RequestBody FoodPackageUpdateRequest request,
                                                               Authentication authentication) {
        String storeId = getCurrentStoreId(authentication);
        
        // 권한 체크: 해당 음식 패키지가 현재 사용자의 가게에 속하는지 확인
        FoodPackage existingPackage = foodPackageService.getFoodPackageById(id);
        if (!existingPackage.getStoreId().equals(storeId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        FoodPackage foodPackage = foodPackageService.updateFoodPackage(
                FoodPackageUpdateCommand.builder()
                        .packageId(id)
                        .name(request.getName())
                        .description(request.getDescription())
                        .originalPrice(request.getOriginalPrice())
                        .discountPrice(request.getDiscountPrice())
                        .quantity(request.getQuantity())
                        .imageUrl(request.getImageUrl())
                        .category(request.getCategory())
                        .pickupStartTime(request.getPickupStartTime())
                        .pickupEndTime(request.getPickupEndTime())
                        .build()
        );

        FoodPackageResponse response = FoodPackageResponse.from(foodPackage);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<Void> reserveFoodPackage(@PathVariable String id, @RequestParam Integer quantity) {
        foodPackageService.reserveFoodPackage(id, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/cancel-reservation")
    public ResponseEntity<Void> cancelFoodPackageReservation(@PathVariable String id, @RequestParam Integer quantity) {
        foodPackageService.cancelFoodPackageReservation(id, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/sold-out")
    public ResponseEntity<Void> markAsSoldOut(@PathVariable String id, Authentication authentication) {
        String storeId = getCurrentStoreId(authentication);
        
        // 권한 체크: 해당 음식 패키지가 현재 사용자의 가게에 속하는지 확인
        FoodPackage existingPackage = foodPackageService.getFoodPackageById(id);
        if (!existingPackage.getStoreId().equals(storeId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        foodPackageService.markFoodPackageAsSoldOut(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/expired")
    public ResponseEntity<Void> markAsExpired(@PathVariable String id, Authentication authentication) {
        String storeId = getCurrentStoreId(authentication);
        
        // 권한 체크: 해당 음식 패키지가 현재 사용자의 가게에 속하는지 확인
        FoodPackage existingPackage = foodPackageService.getFoodPackageById(id);
        if (!existingPackage.getStoreId().equals(storeId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        foodPackageService.markFoodPackageAsExpired(id);
        return ResponseEntity.ok().build();
    }

    private String getCurrentStoreId(Authentication authentication) {
        // 실제 가게 ID 추출 로직 구현
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("인증되지 않은 사용자입니다.");
        }
        
        // JWT 토큰에서 사용자 정보 추출
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            org.springframework.security.core.userdetails.UserDetails userDetails = 
                (org.springframework.security.core.userdetails.UserDetails) principal;
            
            // 사용자명에서 가게 ID 추출 (실제 구현에서는 JWT 토큰에서 추출)
            String username = userDetails.getUsername();
            
            // TODO: 실제 JWT 토큰 파싱 로직으로 교체 필요
            // 현재는 사용자명이 가게 ID라고 가정
            return username.startsWith("STORE-") ? username : "STORE-001";
        }
        
        throw new SecurityException("유효하지 않은 인증 정보입니다.");
    }
}
