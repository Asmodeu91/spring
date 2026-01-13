package com.hotel.booking.mapper;

import com.hotel.booking.dto.AuthRequestDTO;
import com.hotel.booking.dto.UserDTO;
import com.hotel.booking.entity.User;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    UserDTO toDTO(User user);

    List<UserDTO> toDTOList(List<User> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "version", ignore = true)
    User toEntity(UserDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "role", constant = "USER")
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "version", ignore = true)
    User toEntity(AuthRequestDTO dto);

    @AfterMapping
    default void setDefaults(@MappingTarget User user, AuthRequestDTO dto) {
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        if (user.getIsActive() == null) {
            user.setIsActive(true);
        }
    }

    @AfterMapping
    default void updateEntity(@MappingTarget User user, UserDTO dto) {
        if (dto.getIsActive() == null) {
            user.setIsActive(true);
        }
    }
}