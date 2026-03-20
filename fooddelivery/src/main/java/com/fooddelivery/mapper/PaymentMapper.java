package com.fooddelivery.mapper;

import com.fooddelivery.dto.PaymentResponseDto;
import com.fooddelivery.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "orderId", source = "order.id")
    PaymentResponseDto toResponse(PaymentEntity source);
}
