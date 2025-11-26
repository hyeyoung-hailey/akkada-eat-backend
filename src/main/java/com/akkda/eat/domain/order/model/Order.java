package com.akkda.eat.domain.order.model;

import com.akkda.eat.domain.entity.BaseAggregateRoot;
import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.order.value.OrderId;
import com.akkda.eat.domain.order.value.OrderInfo;
import com.akkda.eat.domain.order.value.QRCodeInfo;
import com.akkda.eat.domain.order.event.OrderCreatedEvent;
import com.akkda.eat.domain.order.event.OrderConfirmedEvent;
import com.akkda.eat.domain.order.event.OrderCompletedEvent;
import com.akkda.eat.domain.order.event.OrderCancelledEvent;
import com.akkda.eat.domain.order.type.OrderStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_order_user_id", columnList = "user_id"),
    @Index(name = "idx_order_status", columnList = "status"),
    @Index(name = "idx_order_created_at", columnList = "created_at"),
    @Index(name = "idx_order_user_status", columnList = "user_id, status"),
    @Index(name = "idx_order_user_created_at", columnList = "user_id, created_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseAggregateRoot {

    @EmbeddedId
    private OrderId orderId;
    
    @Embedded
    private OrderInfo orderInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private List<OrderItem> orderItems = new ArrayList<>();

    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;

    @Embedded
    private QRCodeInfo qrCodeInfo;

    private LocalDateTime expectedPickupTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus orderStatus;

    private String cancellationReason;
    private LocalDateTime cancelledAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Order(OrderId orderId, OrderInfo orderInfo, User user, 
                 LocalDateTime expectedPickupTime) {
        this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.orderInfo = Objects.requireNonNull(orderInfo, "Order info cannot be null");
        this.user = Objects.requireNonNull(user, "User cannot be null");
        this.expectedPickupTime = Objects.requireNonNull(expectedPickupTime, "Expected pickup time cannot be null");
        
        this.originalAmount = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.finalAmount = BigDecimal.ZERO;
        
        this.orderStatus = OrderStatus.CREATED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // 주문 생성 이벤트 발행
        addDomainEvent(new OrderCreatedEvent(this, this.orderId.getValue(), 
                this.user.getId().getValue(), getStoreId()));
    }

    public void addOrderItem(OrderItem orderItem) {
        Objects.requireNonNull(orderItem, "Order item cannot be null");
        
        if (orderStatus != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot add items to non-created order");
        }
        
        this.orderItems.add(orderItem);
        orderItem.setOrderId(orderId.getValue());
        
        // 금액 재계산
        recalculateAmounts();
        this.updatedAt = LocalDateTime.now();
    }

    public void applyDiscount(BigDecimal discountAmount) {
        Objects.requireNonNull(discountAmount, "Discount amount cannot be null");
        
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative");
        }
        
        if (discountAmount.compareTo(originalAmount) > 0) {
            throw new IllegalArgumentException("Discount amount cannot exceed original amount");
        }
        
        this.discountAmount = discountAmount;
        this.finalAmount = originalAmount.subtract(discountAmount);
        this.updatedAt = LocalDateTime.now();
    }

    public void confirmPayment() {
        if (!orderStatus.canTransitionTo(OrderStatus.PAID)) {
            throw new IllegalStateException("Cannot transition from " + orderStatus + " to PAID");
        }
        
        if (orderItems.isEmpty()) {
            throw new IllegalStateException("Cannot pay for order without items");
        }
        
        this.orderStatus = OrderStatus.PAID;
        this.qrCodeInfo = QRCodeInfo.generate(orderId.getValue());
        this.updatedAt = LocalDateTime.now();
        
        // 결제 완료 이벤트 발행
        addDomainEvent(new OrderConfirmedEvent(this, this.orderId.getValue(), 
                this.user.getId().getValue(), getStoreId()));
    }

    public void prepareForPickup() {
        if (!orderStatus.canTransitionTo(OrderStatus.PREPARING)) {
            throw new IllegalStateException("Cannot transition from " + orderStatus + " to PREPARING");
        }
        
        this.orderStatus = OrderStatus.PREPARING;
        this.updatedAt = LocalDateTime.now();
    }

    public void readyForPickup() {
        if (!orderStatus.canTransitionTo(OrderStatus.READY_FOR_PICKUP)) {
            throw new IllegalStateException("Cannot transition from " + orderStatus + " to READY_FOR_PICKUP");
        }
        
        this.orderStatus = OrderStatus.READY_FOR_PICKUP;
        this.updatedAt = LocalDateTime.now();
    }

    public void completePickup() {
        if (!orderStatus.canTransitionTo(OrderStatus.COMPLETED)) {
            throw new IllegalStateException("Cannot transition from " + orderStatus + " to COMPLETED");
        }
        
        this.orderStatus = OrderStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
        
        // 주문 완료 이벤트 발행
        addDomainEvent(new OrderCompletedEvent(this, this.orderId.getValue(), 
                this.user.getId().getValue(), getStoreId()));
    }

    public void cancel(String reason) {
        if (!orderStatus.canTransitionTo(OrderStatus.CANCELLED)) {
            throw new IllegalStateException("Cannot cancel order in " + orderStatus + " status");
        }
        
        // 결제 후 5분 이내에만 취소 가능
        if (orderStatus == OrderStatus.PAID) {
            LocalDateTime paymentTime = getPaymentTime();
            if (paymentTime != null && paymentTime.plusMinutes(5).isBefore(LocalDateTime.now())) {
                throw new IllegalStateException("Cannot cancel order after 5 minutes of payment");
            }
        }
        
        this.orderStatus = OrderStatus.CANCELLED;
        this.cancellationReason = reason;
        this.cancelledAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // 주문 취소 이벤트 발행
        addDomainEvent(new OrderCancelledEvent(this, this.orderId.getValue(), 
                this.user.getId().getValue(), getStoreId(), reason));
    }

    public boolean canBeCancelled() {
        return orderStatus.canTransitionTo(OrderStatus.CANCELLED);
    }

    public boolean isPickupExpired(LocalDateTime now) {
        if (expectedPickupTime == null) return false;
        return now.isAfter(expectedPickupTime.plusMinutes(30)); // 예상 픽업 시간 + 30분
    }

    public BigDecimal calculateTotalAmount() {
        return orderItems.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void recalculateAmounts() {
        this.originalAmount = calculateTotalAmount();
        this.finalAmount = originalAmount.subtract(discountAmount);
    }

    private LocalDateTime getPaymentTime() {
        // 실제로는 결제 시간을 별도로 저장해야 함
        // 여기서는 간단히 상태가 PAID로 변경된 시간으로 가정
        return updatedAt;
    }

    private Long getStoreId() {
        if (orderItems.isEmpty()) {
            return null;
        }
        return Long.valueOf(orderItems.get(0).getFoodPackage().getStoreId());
    }

    public OrderId getId() {
        return orderId;
    }
}
