package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Review entity representing reviews of hotels and rooms.
 *
 * This entity maintains reviews and ratings submitted for hotels and rooms
 * in the Hotel Service.
 *
 * Args:
 *     id: Unique identifier for the review
 *     hotel: Reference to the reviewed hotel
 *     room: Reference to the reviewed room (optional)
 *     userId: ID of the user who submitted the review
 *     bookingId: Reference to the associated booking
 *     rating: Rating value (1-5)
 *     title: Review title
 *     content: Review content
 *     status: Review status (PENDING, APPROVED, REJECTED, HIDDEN)
 *     helpful: Number of helpful votes
 *     unhelpful: Number of unhelpful votes
 *     isVerifiedBooking: Whether review is from verified booking
 *     createdAt: Creation timestamp
 *     updatedAt: Update timestamp
 *     approvedAt: Approval timestamp
 */
@Entity
@Table(name = "reviews", indexes = {
        @Index(name = "idx_review_hotel_id", columnList = "hotel_id"),
        @Index(name = "idx_review_room_id", columnList = "room_id"),
        @Index(name = "idx_review_status", columnList = "status"),
        @Index(name = "idx_review_rating", columnList = "rating"),
        @Index(name = "idx_review_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false, foreignKey = @ForeignKey(name = "fk_review_hotel"))
    private Hotel hotel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", foreignKey = @ForeignKey(name = "fk_review_room"))
    private Room room;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(nullable = false)
    private Integer rating;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 20)
    private String status; // PENDING, APPROVED, REJECTED, HIDDEN

    @Column(name = "helpful", nullable = false)
    private Integer helpful = 0;

    @Column(name = "unhelpful", nullable = false)
    private Integer unhelpful = 0;

    @Column(name = "is_verified_booking", nullable = false)
    private Boolean isVerifiedBooking = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Version
    private Long version;

    /**
     * Called before persisting a new review entity.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "PENDING";
        }
        if (this.helpful == null) {
            this.helpful = 0;
        }
        if (this.unhelpful == null) {
            this.unhelpful = 0;
        }
        if (this.isVerifiedBooking == null) {
            this.isVerifiedBooking = false;
        }
    }

    /**
     * Called before updating an existing review entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Checks if review is approved.
     *
     * Returns:
     *     boolean: true if status is APPROVED
     */
    public boolean isApproved() {
        return "APPROVED".equals(status);
    }

    /**
     * Checks if review is visible to public.
     *
     * Returns:
     *     boolean: true if approved and not hidden
     */
    public boolean isVisible() {
        return isApproved() && !"HIDDEN".equals(status);
    }

    /**
     * Calculates review helpfulness score.
     *
     * Returns:
     *     int: difference between helpful and unhelpful votes
     */
    public int getHelpfulnessScore() {
        return (helpful != null ? helpful : 0) - (unhelpful != null ? unhelpful : 0);
    }
}