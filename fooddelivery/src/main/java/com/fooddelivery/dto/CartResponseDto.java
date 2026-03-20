package com.fooddelivery.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDto(
        Long cartId,
        Long customerId,
        List<CartItemResponseDto> items,
        BigDecimal totalAmount
) {
}
