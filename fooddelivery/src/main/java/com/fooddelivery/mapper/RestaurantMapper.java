package com.fooddelivery.mapper;

import com.fooddelivery.dto.RestaurantCreateRequestDto;
import com.fooddelivery.dto.RestaurantResponseDto;
import com.fooddelivery.entity.RestaurantEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RestaurantMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "menuItems", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    RestaurantEntity toEntity(RestaurantCreateRequestDto source);

    RestaurantResponseDto toResponse(RestaurantEntity source);
}
