package com.fooddelivery.service;

import com.fooddelivery.config.AppProperties;
import com.fooddelivery.dto.CreatePaymentOrderRequestDto;
import com.fooddelivery.dto.PaymentOrderResponseDto;
import com.fooddelivery.dto.PaymentResponseDto;
import com.fooddelivery.dto.PaymentVerificationRequestDto;
import com.fooddelivery.entity.OrderEntity;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.entity.PaymentEntity;
import com.fooddelivery.entity.PaymentStatus;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.mapper.PaymentMapper;
import com.fooddelivery.repository.PaymentRepository;
import com.fooddelivery.util.RazorpaySignatureUtil;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final PaymentMapper paymentMapper;
    private final RazorpayClient razorpayClient;
    private final AppProperties appProperties;
    private final RazorpaySignatureUtil signatureUtil;
    private final EmailNotificationService emailNotificationService;

    @Transactional
    public PaymentOrderResponseDto createPaymentOrder(CreatePaymentOrderRequestDto request, String email) {
        OrderEntity order = orderService.findOrderEntity(request.orderId());
        validateOrderOwner(order, email);

        if (paymentRepository.findByOrderIdAndDeletedFalse(order.getId()).isPresent()) {
            throw new BadRequestException("Payment already initiated for this order");
        }

        String razorpayOrderId;
        try {
            JSONObject options = new JSONObject();
            BigDecimal amountInSubUnits = order.getTotalAmount().multiply(BigDecimal.valueOf(100));
            options.put("amount", amountInSubUnits.intValueExact());
            options.put("currency", "INR");
            options.put("receipt", "order_" + order.getId());

            Order razorpayOrder = razorpayClient.orders.create(options);
            razorpayOrderId = razorpayOrder.get("id");
        } catch (Exception ex) {
            throw new BadRequestException("Failed to create Razorpay order");
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setOrder(order);
        payment.setRazorpayOrderId(razorpayOrderId);
        payment.setStatus(PaymentStatus.CREATED);
        PaymentEntity saved = paymentRepository.save(payment);

        return new PaymentOrderResponseDto(
                saved.getId(),
                order.getId(),
                saved.getRazorpayOrderId(),
                appProperties.getRazorpay().getKey(),
                saved.getStatus()
        );
    }

    @Transactional
    public PaymentResponseDto verifyPayment(PaymentVerificationRequestDto request, String email) {
        PaymentEntity payment = paymentRepository.findByRazorpayOrderIdAndDeletedFalse(request.razorpayOrderId())
                .orElseThrow(() -> new BadRequestException("Payment not found"));

        validateOrderOwner(payment.getOrder(), email);

        String payload = request.razorpayOrderId() + "|" + request.razorpayPaymentId();
        boolean valid = signatureUtil.isSignatureValid(payload, request.razorpaySignature(), appProperties.getRazorpay().getSecret());

        if (!valid) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            throw new BadRequestException("Invalid payment signature");
        }

        payment.setRazorpayPaymentId(request.razorpayPaymentId());
        payment.setSignature(request.razorpaySignature());
        payment.setStatus(PaymentStatus.PAID);
        PaymentEntity saved = paymentRepository.save(payment);

        OrderEntity order = payment.getOrder();
        orderService.updateOrderStatus(order.getId(), OrderStatus.CONFIRMED);
        emailNotificationService.sendPaymentSuccessEmail(
                order.getCustomer().getEmail(),
                order.getCustomer().getFirstName(),
                String.valueOf(order.getId())
        );

        log.info("Payment verified for order={} payment={}", order.getId(), saved.getId());
        return paymentMapper.toResponse(saved);
    }

    private void validateOrderOwner(OrderEntity order, String email) {
        if (!order.getCustomer().getEmail().equalsIgnoreCase(email)) {
            throw new BadRequestException("Order does not belong to authenticated user");
        }
    }
}
