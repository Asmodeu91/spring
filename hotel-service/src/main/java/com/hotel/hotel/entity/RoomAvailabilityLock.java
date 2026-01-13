package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * RoomAvailabilityLock entity for tracking temporary room reservations.
 *
 * This entity maintains temporary locks on rooms during the booking confirmation
 * process to ensure atomicity and prevent race conditions.
 *
 * Args:
 *     id: Unique identifier for the lock
 *     roomId: ID of the locked room
 *     correlationId: Correlation ID for tracking the booking request
 *     startDate: Start date of the reservation
 *     endDate: End date of the reservation
 *     createdAt: Timestamp when lock was created
 *     expiresAt: Timestamp when lock expires
 *     status: Status of the lock (ACTIVE, RELEASED, EXPIRED)
 */
@Entity
@Table(name = "room_availability_locks", indexes = {
        @Index(name = "idx_lock_room_id", columnList = "room_id"),
        @Index(name = "idx_lock_correlation_id", columnList = "correlation_id", unique = true),
        @Index(name = "idx_lock_expires_at", columnList = "expires_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomAvailabilityLock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "correlation_id", nullable = false, unique = true, length = 36)
    private String correlationId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE, RELEASED, EXPIRED

    @Version
    private Long version;

    /**
     * Called before persisting a new lock entity.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "ACTIVE";
        }
    }

    /**
     * Checks if the lock is still valid (not expired and active).
     *
     * Returns:
     *     boolean: true if the lock is still valid
     */
    public boolean isValid() {
        return "ACTIVE".equals(this.status) && LocalDateTime.now().isBefore(this.expiresAt);
    }
}
