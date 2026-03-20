package com.fooddelivery.repository;

import com.fooddelivery.entity.PaymentEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    Optional<PaymentEntity> findByOrderIdAndDeletedFalse(Long orderId);

    Optional<PaymentEntity> findByRazorpayOrderIdAndDeletedFalse(String razorpayOrderId);
}
