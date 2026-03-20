package com.fooddelivery.dto;

import com.fooddelivery.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponseDto(
        Long id,
        Long customerId,
        Long restaurantId,
        BigDecimal totalAmount,
        OrderStatus status,
        String deliveryAddress,
        List<OrderItemResponseDto> items,
        Instant createdAt
) {
}
