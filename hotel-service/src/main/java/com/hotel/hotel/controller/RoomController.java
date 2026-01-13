package com.hotel.hotel.controller;

import com.hotel.hotel.dto.RoomDTO;
import com.hotel.hotel.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for room management operations.
 *
 * Provides endpoints for managing hotel rooms, checking availability,
 * and retrieving recommended rooms based on booking statistics.
 */
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Room Management", description = "APIs for managing hotel rooms and availability")
public class RoomController {

    private final HotelService hotelService;

    /**
     * Creates a new room in a hotel.
     *
     * Args:
     *     roomDTO: Room data transfer object
     *
     * Returns:
     *     ResponseEntity with created room and HTTP 201 status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new room", description = "Create a new room in a hotel (Admin only)")
    public ResponseEntity<RoomDTO> createRoom(@RequestBody RoomDTO roomDTO) {
        log.info("Creating new room in hotel: {}", roomDTO.getHotelId());
        RoomDTO created = hotelService.createRoom(roomDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Retrieves all rooms in a specific hotel.
     *
     * Args:
     *     hotelId: Hotel ID
     *
     * Returns:
     *     List of rooms in the hotel
     */
    @GetMapping
    @Operation(summary = "Get all rooms", description = "Retrieve all available rooms")
    public ResponseEntity<List<RoomDTO>> getRoomsByHotel(
            @RequestParam(required = false) Long hotelId) {
        log.info("Fetching rooms for hotel: {}", hotelId);
        List<RoomDTO> rooms;
        if (hotelId != null) {
            rooms = hotelService.getRoomsByHotel(hotelId);
        } else {
            rooms = hotelService.getAllAvailableRooms();
        }
        return ResponseEntity.ok(rooms);
    }

    /**
     * Retrieves recommended rooms based on booking statistics.
     *
     * Recommended rooms are sorted by the number of times booked (ascending)
     * to encourage balanced load distribution across rooms.
     *
     * Args:
     *     hotelId: Optional hotel ID to filter recommendations
     *
     * Returns:
     *     List of recommended rooms sorted by booking frequency
     */
    @GetMapping("/recommend")
    @Operation(summary = "Get recommended rooms",
            description = "Get available rooms sorted by booking frequency for load balancing")
    public ResponseEntity<List<RoomDTO>> getRecommendedRooms(
            @RequestParam(required = false) Long hotelId) {
        log.info("Fetching recommended rooms");
        List<RoomDTO> recommended = hotelService.getRecommendedRooms();
        return ResponseEntity.ok(recommended);
    }

    /**
     * Retrieves available rooms for a specific date range.
     *
     * Args:
     *     hotelId: Hotel ID
     *     startDate: Check-in date
     *     endDate: Check-out date
     *
     * Returns:
     *     List of available rooms for the specified period
     */
    @GetMapping("/available")
    @Operation(summary = "Get available rooms", description = "Get available rooms for a specific date range")
    public ResponseEntity<List<RoomDTO>> getAvailableRooms(
            @RequestParam Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Fetching available rooms for hotel: {} from {} to {}", hotelId, startDate, endDate);
        List<RoomDTO> available = hotelService.getAvailableRooms(hotelId, startDate, endDate);
        return ResponseEntity.ok(available);
    }

    /**
     * Retrieves a room by ID.
     *
     * Args:
     *     id: Room ID
     *
     * Returns:
     *     ResponseEntity with the room
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID", description = "Retrieve a specific room by its ID")
    public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
        log.info("Fetching room with id: {}", id);
        RoomDTO room = hotelService.getRoomById(id);
        return ResponseEntity.ok(room);
    }

    /**
     * Updates an existing room.
     *
     * Args:
     *     id: Room ID
     *     roomDTO: Updated room data
     *
     * Returns:
     *     ResponseEntity with updated room
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update room", description = "Update an existing room (Admin only)")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable Long id, @RequestBody RoomDTO roomDTO) {
        log.info("Updating room with id: {}", id);
        RoomDTO updated = hotelService.updateRoom(id, roomDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a room.
     *
     * Args:
     *     id: Room ID
     *
     * Returns:
     *     ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete room", description = "Delete a room (Admin only)")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        log.info("Deleting room with id: {}", id);
        hotelService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
}
