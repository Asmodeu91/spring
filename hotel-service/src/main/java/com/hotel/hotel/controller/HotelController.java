package com.hotel.hotel.controller;

import com.hotel.hotel.dto.HotelDTO;
import com.hotel.hotel.dto.HotelStatisticsDTO;
import com.hotel.hotel.dto.RoomDTO;
import com.hotel.hotel.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for hotel management operations.
 *
 * Provides endpoints for managing hotels and rooms, including CRUD operations
 * and availability queries. Some endpoints are restricted to administrators.
 */
@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Hotel Management", description = "APIs for managing hotels and rooms")
public class HotelController {

    private final HotelService hotelService;

    /**
     * Creates a new hotel.
     *
     * Args:
     *     hotelDTO: Hotel data transfer object
     *
     * Returns:
     *     ResponseEntity with created hotel and HTTP 201 status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new hotel", description = "Create a new hotel (Admin only)")
    public ResponseEntity<HotelDTO> createHotel(@RequestBody HotelDTO hotelDTO) {
        log.info("Creating new hotel: {}", hotelDTO.getName());
        HotelDTO created = hotelService.createHotel(hotelDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Retrieves all hotels with pagination.
     *
     * Args:
     *     pageable: Pagination information
     *
     * Returns:
     *     Page of hotels
     */
    @GetMapping
    @Operation(summary = "Get all hotels", description = "Retrieve all available hotels")
    public ResponseEntity<Page<HotelDTO>> getAllHotels(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching all hotels, page: {}", pageable.getPageNumber());
        Page<HotelDTO> hotels = hotelService.getHotels(pageable);
        return ResponseEntity.ok(hotels);
    }

    /**
     * Retrieves a hotel by ID.
     *
     * Args:
     *     id: Hotel ID
     *
     * Returns:
     *     ResponseEntity with the hotel
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Retrieve a specific hotel by its ID")
    public ResponseEntity<HotelDTO> getHotel(@PathVariable Long id) {
        log.info("Fetching hotel with id: {}", id);
        HotelDTO hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(hotel);
    }

    /**
     * Updates an existing hotel.
     *
     * Args:
     *     id: Hotel ID
     *     hotelDTO: Updated hotel data
     *
     * Returns:
     *     ResponseEntity with updated hotel
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update hotel", description = "Update an existing hotel (Admin only)")
    public ResponseEntity<HotelDTO> updateHotel(@PathVariable Long id, @RequestBody HotelDTO hotelDTO) {
        log.info("Updating hotel with id: {}", id);
        HotelDTO updated = hotelService.updateHotel(id, hotelDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * Deletes a hotel.
     *
     * Args:
     *     id: Hotel ID
     *
     * Returns:
     *     ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete hotel", description = "Delete a hotel (Admin only)")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        log.info("Deleting hotel with id: {}", id);
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Gets statistics for a hotel.
     *
     * Args:
     *     id: Hotel ID
     *     fromDate: Start date for statistics
     *     toDate: End date for statistics
     *
     * Returns:
     *     HotelStatisticsDTO with occupancy and booking statistics
     */
    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get hotel statistics", description = "Get occupancy and booking statistics (Admin only)")
    public ResponseEntity<HotelStatisticsDTO> getStatistics(
            @PathVariable Long id,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate) {
        log.info("Fetching statistics for hotel: {}", id);
        HotelStatisticsDTO stats = hotelService.getStatistics(id, fromDate, toDate);
        return ResponseEntity.ok(stats);
    }
}
