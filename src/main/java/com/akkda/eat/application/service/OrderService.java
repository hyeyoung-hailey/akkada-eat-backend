package com.akkda.eat.application.service;

import com.akkda.eat.domain.order.model.Order;
import com.akkda.eat.domain.order.value.OrderId;
import com.akkda.eat.domain.order.value.OrderInfo;
import com.akkda.eat.domain.order.repository.OrderRepository;
import com.akkda.eat.domain.order.type.OrderStatus;
import com.akkda.eat.domain.order.model.OrderItem;
import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.event.EventRouter;
import com.akkda.eat.exception.BusinessException;
import com.akkda.eat.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final FoodPackageService foodPackageService;
    private final EventRouter eventRouter;

    public Order createOrder(String userId, String pickupAddress, String pickupInstructions, 
                           String notes, LocalDateTime expectedPickupTime) {
        log.info("Order creation started for UserId: {}", userId);
        
        User user = userService.getUserById(userId);
        OrderId orderId = OrderId.generate();
        OrderInfo orderInfo = OrderInfo.of(pickupAddress, pickupInstructions, notes);
        
        Order order = new Order(orderId, orderInfo, user, expectedPickupTime);
        Order savedOrder = orderRepository.save(order);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedOrder.getDomainEvents());
        savedOrder.clearDomainEvents();

        log.info("Order created successfully - OrderId: {}, UserId: {}", 
                savedOrder.getId().getValue(), userId);
        return savedOrder;
    }

    public Order addOrderItem(String orderIdValue, String foodPackageId, Integer quantity) {
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        FoodPackage foodPackage = foodPackageService.getFoodPackageById(foodPackageId);
        
        OrderItem orderItem = OrderItem.builder()
                .foodPackage(foodPackage)
                .quantity(quantity)
                .unitPrice(foodPackage.getFoodPackageInfo().getDiscountPrice())
                .build();

        order.addOrderItem(orderItem);
        
        // 재고 예약
        foodPackageService.reserveFoodPackage(foodPackageId, quantity);
        
        return orderRepository.save(order);
    }

    public Order applyDiscount(String orderIdValue, BigDecimal discountAmount) {
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        
        order.applyDiscount(discountAmount);
        
        return orderRepository.save(order);
    }

    public Order confirmPayment(String orderIdValue) {
        log.info("Order payment confirmation started for OrderId: {}", orderIdValue);
        
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        order.confirmPayment();
        
        Order savedOrder = orderRepository.save(order);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedOrder.getDomainEvents());
        savedOrder.clearDomainEvents();

        log.info("Order payment confirmed successfully - OrderId: {}", orderIdValue);
        return savedOrder;
    }

    public Order prepareForPickup(String orderIdValue) {
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        
        order.prepareForPickup();
        
        return orderRepository.save(order);
    }

    public Order readyForPickup(String orderIdValue) {
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        
        order.readyForPickup();
        
        return orderRepository.save(order);
    }

    public Order completePickup(String orderIdValue) {
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        
        order.completePickup();
        
        Order savedOrder = orderRepository.save(order);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedOrder.getDomainEvents());
        savedOrder.clearDomainEvents();

        return savedOrder;
    }

    public Order cancelOrder(String orderIdValue, String reason) {
        OrderId orderId = OrderId.of(orderIdValue);
        Order order = getOrderById(orderId);
        
        if (!order.canBeCancelled()) {
            throw BusinessException.of(ErrorCode.ORDER_CANNOT_BE_CANCELLED);
        }
        
        order.cancel(reason);
        
        // 재고 복구
        for (OrderItem item : order.getOrderItems()) {
            foodPackageService.cancelFoodPackageReservation(
                    item.getFoodPackage().getId().getValue(), item.getQuantity());
        }
        
        Order savedOrder = orderRepository.save(order);
        
        // 애그리게이트에서 발행된 이벤트들을 처리
        eventRouter.routeEvents(savedOrder.getDomainEvents());
        savedOrder.clearDomainEvents();

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Order getOrderById(OrderId orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> BusinessException.of(ErrorCode.ORDER_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public Order getOrderById(String orderIdValue) {
        OrderId orderId = OrderId.of(orderIdValue);
        return getOrderById(orderId);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUser(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserAndStatus(String userId, OrderStatus status) {
        return orderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByStore(String storeId) {
        return orderRepository.findByStoreIdOrderByCreatedAtDesc(storeId);
    }
}
