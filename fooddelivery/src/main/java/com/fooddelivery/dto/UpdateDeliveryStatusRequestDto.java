package com.fooddelivery.dto;

import com.fooddelivery.entity.DeliveryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateDeliveryStatusRequestDto(
        @NotNull DeliveryStatus status,
        @NotBlank String currentLocation
) {
}
