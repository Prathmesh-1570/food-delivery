package com.fooddelivery.dto;

import java.math.BigDecimal;

public record CartItemResponseDto(
        Long id,
        Long menuItemId,
        String itemName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal totalPrice
) {
}
