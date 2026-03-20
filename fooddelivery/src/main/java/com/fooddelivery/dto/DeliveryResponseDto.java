package com.fooddelivery.dto;

import com.fooddelivery.entity.DeliveryStatus;

public record DeliveryResponseDto(
        Long id,
        Long orderId,
        Long deliveryAgentId,
        DeliveryStatus status,
        String currentLocation
) {
}
