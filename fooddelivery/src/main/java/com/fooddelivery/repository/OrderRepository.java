package com.fooddelivery.repository;

import com.fooddelivery.entity.OrderEntity;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Page<OrderEntity> findByCustomerIdAndDeletedFalse(Long customerId, Pageable pageable);

    Optional<OrderEntity> findByIdAndDeletedFalse(Long orderId);
}
