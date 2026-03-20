package com.fooddelivery.mapper;

import com.fooddelivery.dto.RegisterRequestDto;
import com.fooddelivery.dto.UserResponseDto;
import com.fooddelivery.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "enabled", constant = "true")
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserEntity toEntity(RegisterRequestDto source);

    UserResponseDto toResponse(UserEntity source);
}
