package com.fooddelivery.dto;

import jakarta.validation.constraints.NotNull;

public record AssignDeliveryRequestDto(
        @NotNull Long orderId,
        @NotNull Long deliveryAgentId
) {
}
