package com.fooddelivery.dto;

import com.fooddelivery.entity.PaymentStatus;

public record PaymentOrderResponseDto(
        Long paymentId,
        Long orderId,
        String razorpayOrderId,
        String razorpayKey,
        PaymentStatus status
) {
}
