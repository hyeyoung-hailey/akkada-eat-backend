package com.akkda.eat.api.dto.order;

import com.akkda.eat.domain.order.model.Order;
import com.akkda.eat.domain.order.type.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class OrderResponse {
    private String id;
    private String userId;
    private String userName;
    private OrderStatus orderStatus;
    private BigDecimal finalAmount;
    private String pickupAddress;
    private String pickupInstructions;
    private LocalDateTime expectedPickupTime;
    private String notes;
    private List<OrderItemResponse> orderItems;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .id(order.getId().getValue())
                .userId(order.getUser().getId().getValue())
                .userName(order.getUser().getUserInfo().getName())
                .orderStatus(order.getOrderStatus())
                .finalAmount(order.getFinalAmount())
                .pickupAddress(order.getOrderInfo().getPickupAddress())
                .pickupInstructions(order.getOrderInfo().getPickupInstructions())
                .expectedPickupTime(order.getExpectedPickupTime())
                .notes(order.getOrderInfo().getNotes())
                .orderItems(order.getOrderItems().stream()
                        .map(OrderItemResponse::from)
                        .collect(Collectors.toList()))
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
