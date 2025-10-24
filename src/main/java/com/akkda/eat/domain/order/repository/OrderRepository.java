package com.akkda.eat.domain.order.repository;

import com.akkda.eat.domain.order.model.Order;
import com.akkda.eat.domain.order.value.OrderId;
import com.akkda.eat.domain.order.type.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, OrderId> {

    List<Order> findByUserId(String userId);

    List<Order> findByOrderStatus(OrderStatus orderStatus);

    @Query("SELECT o FROM Order o WHERE o.user.id.value = :userId ORDER BY o.createdAt DESC")
    List<Order> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId);

    @Query("SELECT o FROM Order o WHERE o.user.id.value = :userId AND o.orderStatus = :orderStatus ORDER BY o.createdAt DESC")
    List<Order> findByUserIdAndStatusOrderByCreatedAtDesc(@Param("userId") String userId, @Param("orderStatus") OrderStatus orderStatus);

    @Query("SELECT o FROM Order o WHERE o.orderStatus = :orderStatus AND o.expectedPickupTime BETWEEN :startTime AND :endTime")
    List<Order> findByStatusAndPickupTimeBetween(@Param("orderStatus") OrderStatus orderStatus, 
                                                @Param("startTime") LocalDateTime startTime, 
                                                @Param("endTime") LocalDateTime endTime);

    @Query("SELECT o FROM Order o JOIN o.orderItems oi WHERE oi.foodPackage.storeId = :storeId ORDER BY o.createdAt DESC")
    List<Order> findByStoreIdOrderByCreatedAtDesc(@Param("storeId") String storeId);
}
