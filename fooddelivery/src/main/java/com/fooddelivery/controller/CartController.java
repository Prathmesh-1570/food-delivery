package com.fooddelivery.controller;

import com.fooddelivery.dto.ApiResponseDto;
import com.fooddelivery.dto.CartItemUpsertRequestDto;
import com.fooddelivery.dto.CartResponseDto;
import com.fooddelivery.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponseDto getMyCart(Authentication authentication) {
        return cartService.getMyCart(authentication.getName());
    }

    @PostMapping("/items")
    public CartResponseDto addOrUpdateItem(Authentication authentication,
                                           @Valid @RequestBody CartItemUpsertRequestDto request) {
        return cartService.addOrUpdateItem(authentication.getName(), request);
    }

    @DeleteMapping("/items/{menuItemId}")
    public CartResponseDto removeItem(Authentication authentication, @PathVariable Long menuItemId) {
        return cartService.removeItem(authentication.getName(), menuItemId);
    }

    @DeleteMapping
    public ResponseEntity<ApiResponseDto> clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
        return ResponseEntity.ok(new ApiResponseDto("Cart cleared"));
    }
}
