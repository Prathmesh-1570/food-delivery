package com.fooddelivery.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MenuItemCreateRequestDto(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 300) String description,
        @NotNull @DecimalMin("0.0") BigDecimal price
) {
}
