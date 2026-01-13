package com.hotel.booking.repository;

import com.hotel.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find by user
    List<Booking> findByUserId(Long userId);
    Page<Booking> findByUserId(Long userId, Pageable pageable);

    // Find by room
    List<Booking> findByRoomId(Long roomId);
    List<Booking> findByRoomIdAndStatusIn(Long roomId, List<String> statuses);

    // Find by hotel
    List<Booking> findByHotelId(Long hotelId);
    Page<Booking> findByHotelId(Long hotelId, Pageable pageable);

    // Find by status
    List<Booking> findByStatus(String status);
    Page<Booking> findByStatus(String status, Pageable pageable);
    List<Booking> findByUserIdAndStatus(Long userId, String status);

    // Find by correlation ID (for idempotency)
    Optional<Booking> findByCorrelationId(String correlationId);

    // Find by date range
    List<Booking> findByStartDateBetween(LocalDate start, LocalDate end);
    List<Booking> findByEndDateBetween(LocalDate start, LocalDate end);

    // Find overlapping bookings for a room
    @Query("SELECT b FROM Booking b WHERE b.roomId = :roomId " +
            "AND b.status IN ('PENDING', 'CONFIRMED') " +
            "AND ((b.startDate <= :endDate AND b.endDate >= :startDate))")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    // Find user bookings with filters
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
            "AND (:status IS NULL OR b.status = :status) " +
            "AND (:startDateFrom IS NULL OR b.startDate >= :startDateFrom) " +
            "AND (:startDateTo IS NULL OR b.startDate <= :startDateTo) " +
            "AND (:hotelId IS NULL OR b.hotelId = :hotelId)")
    Page<Booking> findUserBookingsWithFilters(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("startDateFrom") LocalDate startDateFrom,
            @Param("startDateTo") LocalDate startDateTo,
            @Param("hotelId") Long hotelId,
            Pageable pageable);

    // Count queries
    long countByUserId(Long userId);
    long countByUserIdAndStatus(Long userId, String status);
    long countByRoomId(Long roomId);
    long countByHotelId(Long hotelId);
    long countByHotelIdAndStatus(Long hotelId, String status);

    // Count future bookings
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId " +
            "AND b.startDate > CURRENT_DATE")
    long countFutureBookingsByUserId(@Param("userId") Long userId);

    // Statistics queries
    @Query("SELECT COUNT(b), SUM(b.totalPrice), AVG(b.totalPrice) " +
            "FROM Booking b WHERE b.user.id = :userId AND b.status = 'CONFIRMED'")
    Object[] getUserBookingStats(@Param("userId") Long userId);

    @Query("SELECT b.status, COUNT(b) FROM Booking b WHERE b.user.id = :userId GROUP BY b.status")
    List<Object[]> getBookingStatusCounts(@Param("userId") Long userId);

    // Find bookings that need completion (end date passed but still CONFIRMED)
    @Query("SELECT b FROM Booking b WHERE b.status = 'CONFIRMED' " +
            "AND b.endDate < CURRENT_DATE")
    List<Booking> findCompletedBookings();

    // Find bookings that need cancellation (past start date but still PENDING)
    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' " +
            "AND b.startDate < CURRENT_DATE")
    List<Booking> findExpiredPendingBookings();
}