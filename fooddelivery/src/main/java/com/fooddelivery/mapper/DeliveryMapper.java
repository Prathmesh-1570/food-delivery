package com.fooddelivery.mapper;

import com.fooddelivery.dto.DeliveryResponseDto;
import com.fooddelivery.entity.DeliveryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeliveryMapper {

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "deliveryAgentId", source = "deliveryAgent.id")
    DeliveryResponseDto toResponse(DeliveryEntity source);
}
