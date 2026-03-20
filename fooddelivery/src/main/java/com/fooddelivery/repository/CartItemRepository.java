package com.fooddelivery.repository;

import com.fooddelivery.entity.CartItemEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItemEntity, Long> {

    List<CartItemEntity> findByCartIdAndDeletedFalse(Long cartId);

    Optional<CartItemEntity> findByCartIdAndMenuItemIdAndDeletedFalse(Long cartId, Long menuItemId);
}
