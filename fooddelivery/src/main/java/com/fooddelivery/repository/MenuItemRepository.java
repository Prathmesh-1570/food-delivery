package com.fooddelivery.repository;

import com.fooddelivery.entity.MenuItemEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {

    List<MenuItemEntity> findByRestaurantIdAndDeletedFalse(Long restaurantId);
}
