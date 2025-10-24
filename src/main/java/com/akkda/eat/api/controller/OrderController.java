package com.akkda.eat.api.controller;

import com.akkda.eat.api.dto.order.OrderCreateRequest;
import com.akkda.eat.api.dto.order.OrderResponse;
import com.akkda.eat.application.service.OrderService;
import com.akkda.eat.domain.order.model.Order;
import com.akkda.eat.domain.order.type.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "주문 관리", description = "주문 생성, 조회, 수정, 취소 API")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "주문 생성", description = "새로운 주문을 생성합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "주문 생성 성공", 
                    content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "잘못된 요청"),
        @ApiResponse(responseCode = "401", description = "인증 실패")
    })
    public ResponseEntity<OrderResponse> createOrder(
            @Parameter(description = "주문 생성 요청 정보") @Valid @RequestBody OrderCreateRequest request,
            Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        Order order = orderService.createOrder(
                userId,
                request.getPickupAddress(),
                request.getPickupInstructions(),
                request.getNotes(),
                request.getPickupTime()
        );

        OrderResponse response = OrderResponse.from(order);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/items")
    @Operation(summary = "주문에 아이템 추가", description = "기존 주문에 음식 패키지를 추가합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "아이템 추가 성공"),
        @ApiResponse(responseCode = "400", description = "잘못된 요청"),
        @ApiResponse(responseCode = "404", description = "주문 또는 음식 패키지를 찾을 수 없음")
    })
    public ResponseEntity<OrderResponse> addOrderItem(
            @Parameter(description = "주문 ID") @PathVariable String orderId,
            @Parameter(description = "음식 패키지 ID") @RequestParam String foodPackageId,
            @Parameter(description = "수량") @RequestParam Integer quantity,
            Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        // 권한 체크: 주문 소유자인지 확인
        Order existingOrder = orderService.getOrderById(orderId);
        if (!existingOrder.getUser().getId().getValue().equals(userId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        Order order = orderService.addOrderItem(orderId, foodPackageId, quantity);
        OrderResponse response = OrderResponse.from(order);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/confirm-payment")
    @Operation(summary = "결제 확인", description = "주문 결제를 확인합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "결제 확인 성공"),
        @ApiResponse(responseCode = "400", description = "결제를 확인할 수 없음"),
        @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    public ResponseEntity<OrderResponse> confirmPayment(
            @Parameter(description = "주문 ID") @PathVariable String orderId,
            Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        // 권한 체크: 주문 소유자인지 확인
        Order existingOrder = orderService.getOrderById(orderId);
        if (!existingOrder.getUser().getId().getValue().equals(userId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        Order order = orderService.confirmPayment(orderId);
        OrderResponse response = OrderResponse.from(order);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "주문 취소", description = "주문을 취소합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "주문 취소 성공"),
        @ApiResponse(responseCode = "400", description = "주문을 취소할 수 없음"),
        @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    public ResponseEntity<OrderResponse> cancelOrder(
            @Parameter(description = "주문 ID") @PathVariable String orderId,
            @Parameter(description = "취소 사유") @RequestParam String reason,
            Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        // 권한 체크: 주문 소유자인지 확인
        Order existingOrder = orderService.getOrderById(orderId);
        if (!existingOrder.getUser().getId().getValue().equals(userId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        Order order = orderService.cancelOrder(orderId, reason);
        OrderResponse response = OrderResponse.from(order);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/complete-pickup")
    @Operation(summary = "픽업 완료", description = "주문 픽업을 완료합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "픽업 완료 성공"),
        @ApiResponse(responseCode = "400", description = "픽업을 완료할 수 없음"),
        @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    public ResponseEntity<OrderResponse> completePickup(
            @Parameter(description = "주문 ID") @PathVariable String orderId,
            Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        // 권한 체크: 주문 소유자인지 확인
        Order existingOrder = orderService.getOrderById(orderId);
        if (!existingOrder.getUser().getId().getValue().equals(userId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        Order order = orderService.completePickup(orderId);
        OrderResponse response = OrderResponse.from(order);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "주문 조회", description = "특정 주문의 상세 정보를 조회합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "주문 조회 성공"),
        @ApiResponse(responseCode = "404", description = "주문을 찾을 수 없음")
    })
    public ResponseEntity<OrderResponse> getOrder(
            @Parameter(description = "주문 ID") @PathVariable String id,
            Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        // 권한 체크: 주문 소유자인지 확인
        Order existingOrder = orderService.getOrderById(id);
        if (!existingOrder.getUser().getId().getValue().equals(userId)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        Order order = orderService.getOrderById(id);
        OrderResponse response = OrderResponse.from(order);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-orders")
    @Operation(summary = "내 주문 목록 조회", description = "현재 사용자의 모든 주문 목록을 조회합니다")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "주문 목록 조회 성공")
    })
    public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        List<Order> orders = orderService.getOrdersByUser(userId);
        List<OrderResponse> responses = orders.stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/my-orders/{status}")
    public ResponseEntity<List<OrderResponse>> getMyOrdersByStatus(@PathVariable OrderStatus status,
                                                                 Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        List<Order> orders = orderService.getOrdersByUserAndStatus(userId, status);
        List<OrderResponse> responses = orders.stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByStore(@PathVariable String storeId,
                                                               Authentication authentication) {
        String userId = getCurrentUserId(authentication);
        
        // 권한 체크: 가게 소유자인지 확인
        // TODO: StoreService를 통해 가게 소유자 확인 로직 추가 필요
        // 현재는 임시로 사용자 ID가 가게 ID와 일치하는지 확인
        if (!storeId.equals("STORE-" + userId.substring(5))) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        
        List<Order> orders = orderService.getOrdersByStore(storeId);
        List<OrderResponse> responses = orders.stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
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
            
            // 사용자명에서 사용자 ID 추출 (실제 구현에서는 JWT 토큰에서 추출)
            String username = userDetails.getUsername();
            
            // TODO: 실제 JWT 토큰 파싱 로직으로 교체 필요
            // 현재는 사용자명이 사용자 ID라고 가정
            return username.startsWith("USER-") ? username : "USER-001";
        }
        
        throw new SecurityException("유효하지 않은 인증 정보입니다.");
    }
}
