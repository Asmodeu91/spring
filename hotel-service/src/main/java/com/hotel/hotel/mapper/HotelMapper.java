package com.hotel.hotel.mapper;

import com.hotel.hotel.dto.HotelDTO;
import com.hotel.hotel.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * MapStruct mapper interface for Hotel entity and DTO conversions.
 *
 * This mapper provides type-safe conversion methods between Hotel entities
 * and their corresponding DTOs.
 */
@Mapper(componentModel = "spring")
public interface HotelMapper {

    HotelMapper INSTANCE = Mappers.getMapper(HotelMapper.class);

    /**
     * Converts a Hotel entity to HotelDTO.
     *
     * Args:
     *     hotel: Hotel entity to convert
     *
     * Returns:
     *     HotelDTO with mapped fields
     */
    HotelDTO toDTO(Hotel hotel);

    /**
     * Converts a list of Hotel entities to DTOs.
     *
     * Args:
     *     hotels: List of Hotel entities
     *
     * Returns:
     *     List of HotelDTOs
     */
    List<HotelDTO> toDTOList(List<Hotel> hotels);

    /**
     * Converts HotelDTO to Hotel entity.
     *
     * Args:
     *     dto: HotelDTO to convert
     *
     * Returns:
     *     Hotel entity with mapped fields
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Hotel toEntity(HotelDTO dto);

    /**
     * Updates an existing Hotel entity with data from HotelDTO.
     *
     * Args:
     *     dto: HotelDTO with new data
     *     hotel: Hotel entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(HotelDTO dto, @MappingTarget Hotel hotel);
}
