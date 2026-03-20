package com.fooddelivery.repository;

import com.fooddelivery.entity.DeliveryEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<DeliveryEntity, Long> {

    Optional<DeliveryEntity> findByOrderIdAndDeletedFalse(Long orderId);
}
