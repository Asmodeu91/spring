package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * BookingRecord entity for tracking bookings in Hotel Service.
 *
 * This entity maintains temporary records of bookings during the confirmation
 * process and serves as a reference to validate room availability.
 *
 * Args:
 *     id: Unique identifier
 *     roomId: ID of the booked room
 *     bookingId: Reference to the booking in Booking Service
 *     correlationId: Correlation ID for idempotency
 *     startDate: Check-in date
 *     endDate: Check-out date
 *     status: Status of the booking record (PENDING, CONFIRMED, CANCELLED)
 *     createdAt: Creation timestamp
 */
@Entity
@Table(name = "booking_records", indexes = {
        @Index(name = "idx_booking_room_id", columnList = "room_id"),
        @Index(name = "idx_booking_correlation_id", columnList = "correlation_id", unique = true),
        @Index(name = "idx_booking_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "correlation_id", nullable = false, unique = true, length = 36)
    private String correlationId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, length = 20)
    private String status; // PENDING, CONFIRMED, CANCELLED

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "PENDING";
        }
    }
}
