package com.fooddelivery.controller;

import com.fooddelivery.dto.AssignDeliveryRequestDto;
import com.fooddelivery.dto.DeliveryResponseDto;
import com.fooddelivery.dto.UpdateDeliveryStatusRequestDto;
import com.fooddelivery.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/assign")
    public DeliveryResponseDto assignDelivery(@Valid @RequestBody AssignDeliveryRequestDto request) {
        return deliveryService.assignDelivery(request);
    }

    @PreAuthorize("hasRole('DELIVERY_AGENT')")
    @PatchMapping("/{orderId}/status")
    public DeliveryResponseDto updateDeliveryStatus(Authentication authentication,
                                                    @PathVariable Long orderId,
                                                    @Valid @RequestBody UpdateDeliveryStatusRequestDto request) {
        return deliveryService.updateDeliveryStatus(orderId, request, authentication.getName());
    }

    @PreAuthorize("hasAnyRole('ADMIN','DELIVERY_AGENT')")
    @GetMapping("/{orderId}")
    public DeliveryResponseDto getDelivery(@PathVariable Long orderId) {
        return deliveryService.getDelivery(orderId);
    }
}
