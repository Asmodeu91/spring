package com.hotel.hotel.service;

import com.hotel.hotel.dto.AvailabilityRequestDTO;
import com.hotel.hotel.dto.HotelDTO;
import com.hotel.hotel.dto.HotelStatisticsDTO;
import com.hotel.hotel.dto.RoomAvailabilityDTO;
import com.hotel.hotel.dto.RoomDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for hotel and room management operations.
 *
 * Defines business logic for managing hotels, rooms, and their availability.
 * This includes CRUD operations and complex queries for room recommendations
 * and availability confirmation.
 */
public interface HotelService {

    /**
     * Creates a new hotel.
     *
     * Args:
     *     hotelDTO: Hotel data transfer object
     *
     * Returns:
     *     Created HotelDTO with assigned ID
     */
    HotelDTO createHotel(HotelDTO hotelDTO);

    /**
     * Retrieves a hotel by its ID.
     *
     * Args:
     *     id: Hotel ID
     *
     * Returns:
     *     HotelDTO if found
     *
     * Raises:
     *     EntityNotFoundException if hotel not found
     */
    HotelDTO getHotelById(Long id);

    /**
     * Retrieves all hotels with pagination.
     *
     * Args:
     *     pageable: Pagination information
     *
     * Returns:
     *     Page of HotelDTOs
     */
    Page<HotelDTO> getHotels(Pageable pageable);

    /**
     * Retrieves all hotels without pagination.
     *
     * Returns:
     *     List of all HotelDTOs
     */
    List<HotelDTO> getAllHotels();

    /**
     * Updates an existing hotel.
     *
     * Args:
     *     id: Hotel ID
     *     hotelDTO: Updated hotel data
     *
     * Returns:
     *     Updated HotelDTO
     */
    HotelDTO updateHotel(Long id, HotelDTO hotelDTO);

    /**
     * Deletes a hotel.
     *
     * Args:
     *     id: Hotel ID
     */
    void deleteHotel(Long id);

    /**
     * Creates a new room in a hotel.
     *
     * Args:
     *     roomDTO: Room data transfer object
     *
     * Returns:
     *     Created RoomDTO with assigned ID
     */
    RoomDTO createRoom(RoomDTO roomDTO);

    /**
     * Retrieves a room by its ID.
     *
     * Args:
     *     id: Room ID
     *
     * Returns:
     *     RoomDTO if found
     */
    RoomDTO getRoomById(Long id);

    /**
     * Retrieves all rooms for a specific hotel.
     *
     * Args:
     *     hotelId: Hotel ID
     *
     * Returns:
     *     List of RoomDTOs for the hotel
     */
    List<RoomDTO> getRoomsByHotel(Long hotelId);

    /**
     * Retrieves all available rooms in the system.
     *
     * Returns:
     *     List of available RoomDTOs
     */
    List<RoomDTO> getAllAvailableRooms();

    /**
     * Retrieves available rooms for a specific date range.
     *
     * Args:
     *     hotelId: Hotel ID
     *     startDate: Check-in date
     *     endDate: Check-out date
     *
     * Returns:
     *     List of available RoomDTOs for the period
     */
    List<RoomDTO> getAvailableRooms(Long hotelId, LocalDate startDate, LocalDate endDate);

    /**
     * Retrieves recommended rooms sorted by booking frequency.
     *
     * Rooms with fewer bookings are recommended first to ensure
     * balanced load distribution across rooms.
     *
     * Returns:
     *     List of recommended RoomDTOs sorted by times_booked
     */
    List<RoomDTO> getRecommendedRooms();

    /**
     * Updates an existing room.
     *
     * Args:
     *     id: Room ID
     *     roomDTO: Updated room data
     *
     * Returns:
     *     Updated RoomDTO
     */
    RoomDTO updateRoom(Long id, RoomDTO roomDTO);

    /**
     * Deletes a room.
     *
     * Args:
     *     id: Room ID
     */
    void deleteRoom(Long id);

    /**
     * Confirms room availability for a specific date range.
     *
     * Creates a temporary lock on the room to prevent race conditions
     * during the booking confirmation process.
     *
     * Args:
     *     roomId: Room ID to check
     *     request: Availability request with dates and correlation ID
     *
     * Returns:
     *     RoomAvailabilityDTO confirming availability
     *
     * Raises:
     *     RoomNotAvailableException if room is not available
     */
    RoomAvailabilityDTO confirmAvailability(Long roomId, AvailabilityRequestDTO request);

    /**
     * Releases a temporary lock on a room (compensation action).
     *
     * Args:
     *     roomId: Room ID to release
     *     correlationId: Correlation ID of the lock to release
     */
    void releaseRoom(Long roomId, String correlationId);

    /**
     * Finalizes booking by marking pending BookingRecord as CONFIRMED.
     *
     * Args:
     *     roomId: Room ID
     *     correlationId: Correlation ID of the booking to finalize
     */
    void finalizeBooking(Long roomId, String correlationId);

    /**
     * Increments the times_booked counter for a room.
     *
     * Args:
     *     roomId: Room ID to update
     */
    void incrementTimesBooked(Long roomId);

    /**
     * Gets statistics for a hotel including occupancy rates.
     *
     * Args:
     *     hotelId: Hotel ID
     *     fromDate: Start date for statistics (optional)
     *     toDate: End date for statistics (optional)
     *
     * Returns:
     *     HotelStatisticsDTO with aggregated metrics
     */
    HotelStatisticsDTO getStatistics(Long hotelId, LocalDate fromDate, LocalDate toDate);
}
