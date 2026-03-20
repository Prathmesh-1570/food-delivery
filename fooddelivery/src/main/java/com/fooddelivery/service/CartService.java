package com.fooddelivery.service;

import com.fooddelivery.dto.CartItemResponseDto;
import com.fooddelivery.dto.CartItemUpsertRequestDto;
import com.fooddelivery.dto.CartResponseDto;
import com.fooddelivery.entity.CartEntity;
import com.fooddelivery.entity.CartItemEntity;
import com.fooddelivery.entity.MenuItemEntity;
import com.fooddelivery.entity.UserEntity;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.repository.CartItemRepository;
import com.fooddelivery.repository.CartRepository;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MenuItemRepository menuItemRepository;

    @Transactional(readOnly = true)
    public CartResponseDto getMyCart(String email) {
        UserEntity customer = findUserByEmail(email);
        CartEntity cart = getOrCreateCart(customer);
        return toCartResponse(cart);
    }

    @Transactional
    public CartResponseDto addOrUpdateItem(String email, CartItemUpsertRequestDto request) {
        UserEntity customer = findUserByEmail(email);
        CartEntity cart = getOrCreateCart(customer);

        MenuItemEntity menuItem = menuItemRepository.findById(request.menuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));

        CartItemEntity cartItem = cartItemRepository
                .findByCartIdAndMenuItemIdAndDeletedFalse(cart.getId(), menuItem.getId())
                .orElseGet(() -> {
                    CartItemEntity entity = new CartItemEntity();
                    entity.setCart(cart);
                    entity.setMenuItem(menuItem);
                    return entity;
                });

        cartItem.setQuantity(request.quantity());
        cartItemRepository.save(cartItem);

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponseDto removeItem(String email, Long menuItemId) {
        UserEntity customer = findUserByEmail(email);
        CartEntity cart = getOrCreateCart(customer);

        CartItemEntity cartItem = cartItemRepository
                .findByCartIdAndMenuItemIdAndDeletedFalse(cart.getId(), menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        cartItem.setDeleted(true);
        cartItemRepository.save(cartItem);

        return toCartResponse(cart);
    }

    @Transactional
    public void clearCart(String email) {
        UserEntity customer = findUserByEmail(email);
        CartEntity cart = getOrCreateCart(customer);
        List<CartItemEntity> items = cartItemRepository.findByCartIdAndDeletedFalse(cart.getId());
        items.forEach(item -> item.setDeleted(true));
        cartItemRepository.saveAll(items);
    }

    @Transactional(readOnly = true)
    public CartEntity getOrCreateCart(UserEntity customer) {
        return cartRepository.findByCustomerIdAndDeletedFalse(customer.getId())
                .orElseGet(() -> {
                    CartEntity cart = new CartEntity();
                    cart.setCustomer(customer);
                    return cartRepository.save(cart);
                });
    }

    @Transactional(readOnly = true)
    public List<CartItemEntity> getActiveItems(Long cartId) {
        return cartItemRepository.findByCartIdAndDeletedFalse(cartId);
    }

    private CartResponseDto toCartResponse(CartEntity cart) {
        List<CartItemResponseDto> itemDtos = cartItemRepository.findByCartIdAndDeletedFalse(cart.getId())
                .stream()
                .map(this::toCartItemResponse)
                .toList();

        BigDecimal total = itemDtos.stream()
                .map(CartItemResponseDto::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponseDto(cart.getId(), cart.getCustomer().getId(), itemDtos, total);
    }

    private CartItemResponseDto toCartItemResponse(CartItemEntity item) {
        BigDecimal lineTotal = item.getMenuItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponseDto(
                item.getId(),
                item.getMenuItem().getId(),
                item.getMenuItem().getName(),
                item.getMenuItem().getPrice(),
                item.getQuantity(),
                lineTotal
        );
    }

    private UserEntity findUserByEmail(String email) {
        return userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
