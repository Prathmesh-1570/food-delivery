package com.fooddelivery.service;

import com.fooddelivery.dto.CreateOrderRequestDto;
import com.fooddelivery.dto.OrderResponseDto;
import com.fooddelivery.entity.CartEntity;
import com.fooddelivery.entity.CartItemEntity;
import com.fooddelivery.entity.OrderEntity;
import com.fooddelivery.entity.OrderItemEntity;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.entity.UserEntity;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.mapper.OrderMapper;
import com.fooddelivery.repository.CartItemRepository;
import com.fooddelivery.repository.OrderItemRepository;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final CartService cartService;
    private final OrderMapper orderMapper;
    private final EmailNotificationService emailNotificationService;

    @Transactional
    public OrderResponseDto createOrderFromCart(String email, CreateOrderRequestDto request) {
        UserEntity customer = findUser(email);
        CartEntity cart = cartService.getOrCreateCart(customer);
        List<CartItemEntity> cartItems = cartService.getActiveItems(cart.getId());

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Long restaurantId = cartItems.getFirst().getMenuItem().getRestaurant().getId();
        boolean singleRestaurant = cartItems.stream()
                .allMatch(item -> item.getMenuItem().getRestaurant().getId().equals(restaurantId));

        if (!singleRestaurant) {
            throw new BadRequestException("Cart items must belong to one restaurant");
        }

        BigDecimal total = cartItems.stream()
                .map(item -> item.getMenuItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OrderEntity order = new OrderEntity();
        order.setCustomer(customer);
        order.setRestaurant(cartItems.getFirst().getMenuItem().getRestaurant());
        order.setDeliveryAddress(request.deliveryAddress());
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.CREATED);

        OrderEntity savedOrder = orderRepository.save(order);

        List<OrderItemEntity> orderItems = cartItems.stream().map(cartItem -> {
            OrderItemEntity item = new OrderItemEntity();
            item.setOrder(savedOrder);
            item.setItemName(cartItem.getMenuItem().getName());
            item.setUnitPrice(cartItem.getMenuItem().getPrice());
            item.setQuantity(cartItem.getQuantity());
            item.setTotalPrice(cartItem.getMenuItem().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            return item;
        }).toList();

        orderItemRepository.saveAll(orderItems);
        cartItems.forEach(item -> item.setDeleted(true));
        cartItemRepository.saveAll(cartItems);

        log.info("Order created id={} by user={}", savedOrder.getId(), email);
        emailNotificationService.sendOrderStatusEmail(customer.getEmail(), customer.getFirstName(), savedOrder.getStatus().name());

        savedOrder.setItems(orderItems);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDto> getMyOrders(String email, Pageable pageable) {
        UserEntity customer = findUser(email);
        return orderRepository.findByCustomerIdAndDeletedFalse(customer.getId(), pageable)
                .map(this::attachItemsAndMap);
    }

    @Transactional(readOnly = true)
    public OrderResponseDto getOrder(Long orderId, String email) {
        UserEntity customer = findUser(email);
        OrderEntity order = orderRepository.findByIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("Order does not belong to current user");
        }

        return attachItemsAndMap(order);
    }

    @Transactional
    public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus status) {
        OrderEntity order = orderRepository.findByIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setStatus(status);
        OrderEntity saved = orderRepository.save(order);
        emailNotificationService.sendOrderStatusEmail(
                saved.getCustomer().getEmail(),
                saved.getCustomer().getFirstName(),
                status.name()
        );

        return attachItemsAndMap(saved);
    }

    @Transactional(readOnly = true)
    public OrderEntity findOrderEntity(Long orderId) {
        return orderRepository.findByIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private OrderResponseDto attachItemsAndMap(OrderEntity order) {
        order.setItems(orderItemRepository.findByOrderIdAndDeletedFalse(order.getId()));
        return orderMapper.toResponse(order);
    }

    private UserEntity findUser(String email) {
        return userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
