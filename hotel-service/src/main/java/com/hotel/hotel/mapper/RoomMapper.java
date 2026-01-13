package com.hotel.hotel.mapper;

import com.hotel.hotel.dto.RoomDTO;
import com.hotel.hotel.entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * MapStruct mapper interface for Room entity and DTO conversions.
 *
 * This mapper provides type-safe conversion methods between Room entities
 * and their corresponding DTOs, including custom mappings for computed fields.
 */
@Mapper(componentModel = "spring")
public interface RoomMapper {

    RoomMapper INSTANCE = Mappers.getMapper(RoomMapper.class);

    /**
     * Converts a Room entity to RoomDTO.
     *
     * Includes custom mapping for the isLocked field which is computed
     * from the lockedUntil timestamp.
     *
     * Args:
     *     room: Room entity to convert
     *
     * Returns:
     *     RoomDTO with mapped fields
     */
    @Mapping(source = "hotel.id", target = "hotelId")
    @Mapping(expression = "java(room.isLocked())", target = "isLocked")
    RoomDTO toDTO(Room room);

    /**
     * Converts a list of Room entities to DTOs.
     *
     * Args:
     *     rooms: List of Room entities
     *
     * Returns:
     *     List of RoomDTOs
     */
    List<RoomDTO> toDTOList(List<Room> rooms);

    /**
     * Converts RoomDTO to Room entity.
     *
     * Args:
     *     dto: RoomDTO to convert
     *
     * Returns:
     *     Room entity with mapped fields
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "lockedUntil", ignore = true)
    @Mapping(target = "lockCorrelationId", ignore = true)
    Room toEntity(RoomDTO dto);

    /**
     * Updates an existing Room entity with data from RoomDTO.
     *
     * Args:
     *     dto: RoomDTO with new data
     *     room: Room entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "lockedUntil", ignore = true)
    @Mapping(target = "lockCorrelationId", ignore = true)
    void updateEntity(RoomDTO dto, @MappingTarget Room room);
}
