package com.fooddelivery.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentVerificationRequestDto(
        @NotBlank String razorpayOrderId,
        @NotBlank String razorpayPaymentId,
        @NotBlank String razorpaySignature
) {
}
