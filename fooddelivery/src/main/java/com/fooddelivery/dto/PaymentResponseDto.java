package com.fooddelivery.dto;

import com.fooddelivery.entity.PaymentStatus;

public record PaymentResponseDto(
        Long id,
        Long orderId,
        String razorpayOrderId,
        String razorpayPaymentId,
        PaymentStatus status
) {
}
