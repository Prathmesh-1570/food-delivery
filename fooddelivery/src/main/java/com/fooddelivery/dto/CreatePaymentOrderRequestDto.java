package com.fooddelivery.dto;

import jakarta.validation.constraints.NotNull;

public record CreatePaymentOrderRequestDto(
        @NotNull Long orderId
) {
}
