package com.fooddelivery.mapper;

import com.fooddelivery.dto.OrderItemResponseDto;
import com.fooddelivery.dto.OrderResponseDto;
import com.fooddelivery.entity.OrderEntity;
import com.fooddelivery.entity.OrderItemEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "restaurantId", source = "restaurant.id")
    @Mapping(target = "items", expression = "java(toOrderItemResponses(source.getItems()))")
    OrderResponseDto toResponse(OrderEntity source);

    List<OrderItemResponseDto> toOrderItemResponses(List<OrderItemEntity> source);
}
