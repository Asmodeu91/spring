package com.hotel.hotel.repository;

import com.hotel.hotel.entity.BookingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BookingRecord entity.
 *
 * Manages temporary booking records during the confirmation process.
 */
@Repository
public interface BookingRecordRepository extends JpaRepository<BookingRecord, Long> {

    /**
     * Finds a booking record by its correlation ID.
     *
     * Args:
     *     correlationId: Correlation ID from the booking request
     *
     * Returns:
     *     Optional containing the booking record if found
     */
    Optional<BookingRecord> findByCorrelationId(String correlationId);

    /**
     * Finds all booking records for a specific room.
     *
     * Args:
     *     roomId: ID of the room
     *
     * Returns:
     *     List of booking records for the room
     */
    List<BookingRecord> findByRoomId(Long roomId);

    /**
     * Finds booking records for a room with specific statuses.
     *
     * Args:
     *     roomId: ID of the room
     *     statuses: List of statuses to filter by
     *
     * Returns:
     *     List of booking records matching criteria
     */
    List<BookingRecord> findByRoomIdAndStatusIn(Long roomId, List<String> statuses);

    /**
     * Finds overlapping booking records for a date range.
     *
     * Args:
     *     roomId: ID of the room
     *     startDate: Check-in date
     *     endDate: Check-out date
     *
     * Returns:
     *     List of overlapping booking records
     */
    @Query("SELECT b FROM BookingRecord b WHERE b.roomId = :roomId " +
            "AND b.startDate <= :endDate AND b.endDate >= :startDate")
    List<BookingRecord> findByRoomIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            @Param("roomId") Long roomId,
            @Param("endDate") LocalDate endDate,
            @Param("startDate") LocalDate startDate);

    /**
     * Counts booking records for a hotel within a date range.
     *
     * Args:
     *     hotelId: ID of the hotel
     *     startDateTime: Start of the period
     *     endDateTime: End of the period
     *
     * Returns:
     *     Count of booking records
     */
    @Query("SELECT COUNT(b) FROM BookingRecord b " +
            "JOIN Room r ON b.roomId = r.id " +
            "WHERE r.hotel.id = :hotelId AND b.createdAt BETWEEN :startDateTime AND :endDateTime")
    long countByRoomHotelIdAndCreatedAtBetween(
            @Param("hotelId") Long hotelId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime);
}
