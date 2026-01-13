package com.hotel.hotel.repository;

import com.hotel.hotel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Room entity.
 *
 * Provides database operations for hotel rooms including availability checking,
 * booking statistics, and room filtering.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * Finds all rooms for a specific hotel.
     *
     * Args:
     *     hotelId: ID of the hotel
     *
     * Returns:
     *     List of rooms in the hotel
     */
    List<Room> findByHotelId(Long hotelId);

    /**
     * Finds available rooms for a specific hotel.
     *
     * Args:
     *     hotelId: ID of the hotel
     *
     * Returns:
     *     List of available rooms
     */
    List<Room> findByHotelIdAndAvailableTrue(Long hotelId);

    /**
     * Finds all available rooms in the system.
     *
     * Returns:
     *     List of all available rooms
     */
    List<Room> findByAvailableTrue();

    /**
     * Finds the most booked rooms.
     *
     * Returns:
     *     List of top 5 most booked rooms
     */
    List<Room> findTop5ByOrderByTimesBookedDesc();

    /**
     * Finds rooms for a hotel that are not booked during a specific date range.
     *
     * Args:
     *     hotelId: ID of the hotel
     *     startDate: Start date of the period
     *     endDate: End date of the period
     *
     * Returns:
     *     List of available rooms for the specified period
     */
    @Query("SELECT r FROM Room r \n" +
            "WHERE r.hotel.id = :hotelId AND r.available = true \n" +
            "AND NOT EXISTS ( \n" +
            "  SELECT br FROM BookingRecord br \n" +
            "  WHERE br.roomId = r.id \n" +
            "    AND br.status IN ('PENDING','CONFIRMED') \n" +
            "    AND br.startDate <= :endDate AND br.endDate >= :startDate \n" +
            ")")
    List<Room> findAvailableRooms(@Param("hotelId") Long hotelId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    /**
     * Checks if a room with specific number exists in a hotel.
     *
     * Args:
     *     number: Room number
     *     hotelId: ID of the hotel
     *
     * Returns:
     *     true if room exists, false otherwise
     */
    boolean existsByNumberAndHotelId(String number, Long hotelId);

    /**
     * Counts rooms in a hotel.
     *
     * Args:
     *     hotelId: ID of the hotel
     *
     * Returns:
     *     Count of rooms in the hotel
     */
    long countByHotelId(Long hotelId);

    /**
     * Counts available rooms in a hotel.
     *
     * Args:
     *     hotelId: ID of the hotel
     *
     * Returns:
     *     Count of available rooms
     */
    long countByHotelIdAndAvailableTrue(Long hotelId);

    /**
     * Counts all available rooms in the system.
     *
     * Returns:
     *     Count of available rooms
     */
    long countByAvailableTrue();
}
