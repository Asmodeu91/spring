package com.hotel.hotel.repository;

import com.hotel.hotel.entity.RoomAvailabilityLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for RoomAvailabilityLock entity.
 *
 * Manages temporary locks on rooms during the booking confirmation process
 * to ensure atomicity and prevent race conditions.
 */
@Repository
public interface RoomAvailabilityLockRepository extends JpaRepository<RoomAvailabilityLock, Long> {

    /**
     * Finds a lock by its correlation ID (used for idempotency).
     *
     * Args:
     *     correlationId: Correlation ID from the booking request
     *
     * Returns:
     *     Optional containing the lock if found
     */
    Optional<RoomAvailabilityLock> findByCorrelationId(String correlationId);

    /**
     * Finds all active locks for a specific room.
     *
     * Args:
     *     roomId: ID of the room
     *
     * Returns:
     *     List of active locks for the room
     */
    @Query("SELECT l FROM RoomAvailabilityLock l WHERE l.roomId = :roomId AND l.status = 'ACTIVE'")
    List<RoomAvailabilityLock> findActiveLocksByRoomId(@Param("roomId") Long roomId);

    /**
     * Finds locks that have expired.
     *
     * Args:
     *     now: Current timestamp
     *
     * Returns:
     *     List of expired locks
     */
    @Query("SELECT l FROM RoomAvailabilityLock l WHERE l.status = 'ACTIVE' AND l.expiresAt < :now")
    List<RoomAvailabilityLock> findExpiredLocks(@Param("now") LocalDateTime now);

    /**
     * Finds locks for overlapping date ranges.
     *
     * Args:
     *     roomId: ID of the room
     *     startDate: Check-in date
     *     endDate: Check-out date
     *
     * Returns:
     *     List of overlapping locks
     */
    @Query("SELECT l FROM RoomAvailabilityLock l WHERE l.roomId = :roomId AND l.status = 'ACTIVE' " +
            "AND l.startDate < :endDate AND l.endDate > :startDate")
    List<RoomAvailabilityLock> findOverlappingLocks(@Param("roomId") Long roomId,
                                                   @Param("startDate") java.time.LocalDate startDate,
                                                   @Param("endDate") java.time.LocalDate endDate);
}
