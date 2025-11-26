package com.akkda.eat.domain.order.repository;

import com.akkda.eat.domain.order.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(String orderId);

    List<OrderItem> findByFoodPackageId(String foodPackageId);
}
