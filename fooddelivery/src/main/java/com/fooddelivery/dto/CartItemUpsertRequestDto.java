package com.fooddelivery.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemUpsertRequestDto(
        @NotNull Long menuItemId,
        @NotNull @Min(1) Integer quantity
) {
}
