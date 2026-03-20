package com.fooddelivery.dto;

public record RestaurantResponseDto(
        Long id,
        String name,
        String address,
        String phone,
        boolean active
) {
}
