package com.fooddelivery.repository;

import com.fooddelivery.entity.OrderItemEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {

    List<OrderItemEntity> findByOrderIdAndDeletedFalse(Long orderId);
}
