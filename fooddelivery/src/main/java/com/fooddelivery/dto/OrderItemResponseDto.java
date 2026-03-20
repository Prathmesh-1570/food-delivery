package com.fooddelivery.dto;

import java.math.BigDecimal;

public record OrderItemResponseDto(
        Long id,
        String itemName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal totalPrice
) {
}
