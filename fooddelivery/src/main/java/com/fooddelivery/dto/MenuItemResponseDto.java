package com.fooddelivery.dto;

import java.math.BigDecimal;

public record MenuItemResponseDto(
        Long id,
        Long restaurantId,
        String name,
        String description,
        BigDecimal price,
        boolean available
) {
}
