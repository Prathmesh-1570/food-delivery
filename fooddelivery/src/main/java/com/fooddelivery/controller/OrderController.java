package com.fooddelivery.controller;

import com.fooddelivery.dto.CreateOrderRequestDto;
import com.fooddelivery.dto.OrderResponseDto;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(Authentication authentication,
                                                        @Valid @RequestBody CreateOrderRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrderFromCart(authentication.getName(), request));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    public Page<OrderResponseDto> myOrders(Authentication authentication,
                                           @PageableDefault(size = 20) Pageable pageable) {
        return orderService.getMyOrders(authentication.getName(), pageable);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/{orderId}")
    public OrderResponseDto getOrder(Authentication authentication, @PathVariable Long orderId) {
        return orderService.getOrder(orderId, authentication.getName());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{orderId}/status")
    public OrderResponseDto updateStatus(@PathVariable Long orderId, @RequestParam OrderStatus status) {
        return orderService.updateOrderStatus(orderId, status);
    }
}
