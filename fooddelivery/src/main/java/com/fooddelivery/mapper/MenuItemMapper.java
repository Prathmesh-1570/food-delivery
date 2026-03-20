package com.fooddelivery.mapper;

import com.fooddelivery.dto.MenuItemResponseDto;
import com.fooddelivery.entity.MenuItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MenuItemMapper {

    @Mapping(target = "restaurantId", source = "restaurant.id")
    MenuItemResponseDto toResponse(MenuItemEntity source);
}
