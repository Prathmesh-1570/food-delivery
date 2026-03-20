package com.fooddelivery.service;

import com.fooddelivery.dto.AssignDeliveryRequestDto;
import com.fooddelivery.dto.DeliveryResponseDto;
import com.fooddelivery.dto.UpdateDeliveryStatusRequestDto;
import com.fooddelivery.entity.DeliveryEntity;
import com.fooddelivery.entity.DeliveryStatus;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.entity.UserEntity;
import com.fooddelivery.entity.UserRole;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.mapper.DeliveryMapper;
import com.fooddelivery.repository.DeliveryRepository;
import com.fooddelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final DeliveryMapper deliveryMapper;

    @Transactional
    public DeliveryResponseDto assignDelivery(AssignDeliveryRequestDto request) {
        if (!userRepository.existsByIdAndRoleAndDeletedFalse(request.deliveryAgentId(), UserRole.DELIVERY_AGENT)) {
            throw new BadRequestException("User is not a delivery agent");
        }

        UserEntity agent = userRepository.findByIdAndDeletedFalse(request.deliveryAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found"));

        DeliveryEntity delivery = deliveryRepository.findByOrderIdAndDeletedFalse(request.orderId())
                .orElseGet(DeliveryEntity::new);

        delivery.setOrder(orderService.findOrderEntity(request.orderId()));
        delivery.setDeliveryAgent(agent);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setCurrentLocation("Assigned to delivery agent");

        orderService.updateOrderStatus(request.orderId(), OrderStatus.OUT_FOR_DELIVERY);
        return deliveryMapper.toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public DeliveryResponseDto updateDeliveryStatus(Long orderId, UpdateDeliveryStatusRequestDto request, String agentEmail) {
        DeliveryEntity delivery = deliveryRepository.findByOrderIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery record not found"));

        if (delivery.getDeliveryAgent() == null || !delivery.getDeliveryAgent().getEmail().equalsIgnoreCase(agentEmail)) {
            throw new BadRequestException("Delivery not assigned to authenticated agent");
        }

        delivery.setStatus(request.status());
        delivery.setCurrentLocation(request.currentLocation());
        DeliveryEntity saved = deliveryRepository.save(delivery);

        if (request.status() == DeliveryStatus.DELIVERED) {
            orderService.updateOrderStatus(orderId, OrderStatus.DELIVERED);
        }

        return deliveryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DeliveryResponseDto getDelivery(Long orderId) {
        DeliveryEntity delivery = deliveryRepository.findByOrderIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery record not found"));
        return deliveryMapper.toResponse(delivery);
    }
}
