package com.fooddelivery.service;

import com.fooddelivery.dto.MenuItemCreateRequestDto;
import com.fooddelivery.dto.MenuItemResponseDto;
import com.fooddelivery.dto.RestaurantCreateRequestDto;
import com.fooddelivery.dto.RestaurantResponseDto;
import com.fooddelivery.entity.MenuItemEntity;
import com.fooddelivery.entity.RestaurantEntity;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.mapper.MenuItemMapper;
import com.fooddelivery.mapper.RestaurantMapper;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantMapper restaurantMapper;
    private final MenuItemMapper menuItemMapper;

    @Transactional
    public RestaurantResponseDto createRestaurant(RestaurantCreateRequestDto request) {
        RestaurantEntity entity = restaurantMapper.toEntity(request);
        return restaurantMapper.toResponse(restaurantRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<RestaurantResponseDto> getRestaurants(Pageable pageable) {
        return restaurantRepository.findAll(pageable).map(restaurantMapper::toResponse);
    }

    @Transactional
    public MenuItemResponseDto addMenuItem(Long restaurantId, MenuItemCreateRequestDto request) {
        RestaurantEntity restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        MenuItemEntity item = new MenuItemEntity();
        item.setRestaurant(restaurant);
        item.setName(request.name());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setAvailable(true);

        return menuItemMapper.toResponse(menuItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponseDto> getMenuItems(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndDeletedFalse(restaurantId)
                .stream()
                .map(menuItemMapper::toResponse)
                .toList();
    }
}
