package com.hotel.booking.repository;

import com.hotel.booking.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    // Find by role
    List<User> findByRole(String role);
    Page<User> findByRole(String role, Pageable pageable);

    // Find active users
    List<User> findByIsActiveTrue();
    Page<User> findByIsActiveTrue(Pageable pageable);

    // Find inactive users
    List<User> findByIsActiveFalse();

    // Find users who haven't logged in recently
    @Query("SELECT u FROM User u WHERE u.lastLogin < :cutoffDate")
    List<User> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Search users by name or email
    @Query("SELECT u FROM User u WHERE " +
            "(:search IS NULL OR " +
            "LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:role IS NULL OR u.role = :role) " +
            "AND (:isActive IS NULL OR u.isActive = :isActive)")
    Page<User> searchUsers(@Param("search") String search,
                           @Param("role") String role,
                           @Param("isActive") Boolean isActive,
                           Pageable pageable);

    // Count queries
    long countByRole(String role);
    long countByIsActive(Boolean isActive);

    // Statistics
    @Query("SELECT COUNT(u), MAX(u.createdAt), MIN(u.createdAt) FROM User u")
    Object[] getUserStatistics();

    // Find users with most bookings
    @Query("SELECT u, COUNT(b) as bookingCount FROM User u " +
            "LEFT JOIN u.bookings b " +
            "WHERE b.status = 'CONFIRMED' " +
            "GROUP BY u " +
            "ORDER BY bookingCount DESC")
    List<Object[]> findTopUsersByBookings(Pageable pageable);
}