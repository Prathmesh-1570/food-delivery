package com.fooddelivery.controller;

import com.fooddelivery.dto.CreatePaymentOrderRequestDto;
import com.fooddelivery.dto.PaymentOrderResponseDto;
import com.fooddelivery.dto.PaymentResponseDto;
import com.fooddelivery.dto.PaymentVerificationRequestDto;
import com.fooddelivery.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/order")
    public ResponseEntity<PaymentOrderResponseDto> createPaymentOrder(Authentication authentication,
                                                                      @Valid @RequestBody CreatePaymentOrderRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createPaymentOrder(request, authentication.getName()));
    }

    @PostMapping("/verify")
    public PaymentResponseDto verifyPayment(Authentication authentication,
                                            @Valid @RequestBody PaymentVerificationRequestDto request) {
        return paymentService.verifyPayment(request, authentication.getName());
    }
}
