package com.hotel.booking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Review entity for user reviews of bookings and accommodations.
 *
 * This entity maintains reviews and ratings submitted by users for their
 * completed bookings.
 *
 * Args:
 *     id: Unique identifier for the review
 *     booking: Reference to the associated booking
 *     user: Reference to the reviewing user
 *     hotelId: Reference to the reviewed hotel
 *     roomId: Reference to the reviewed room
 *     rating: Rating value (1-5)
 *     title: Review title
 *     content: Review content/description
 *     status: Review status (PENDING, APPROVED, REJECTED, HIDDEN)
 *     helpful: Number of users who found this review helpful
 *     unhelpful: Number of users who found this review unhelpful
 *     createdAt: Review creation timestamp
 *     updatedAt: Review update timestamp
 *     approvedAt: Review approval timestamp
 */
@Entity
@Table(name = "reviews", indexes = {
        @Index(name = "idx_review_booking_id", columnList = "booking_id"),
        @Index(name = "idx_review_user_id", columnList = "user_id"),
        @Index(name = "idx_review_hotel_id", columnList = "hotel_id"),
        @Index(name = "idx_review_room_id", columnList = "room_id"),
        @Index(name = "idx_review_status", columnList = "status"),
        @Index(name = "idx_review_rating", columnList = "rating"),
        @Index(name = "idx_review_created_at", columnList = "created_at")
})
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, foreignKey = @ForeignKey(name = "fk_review_booking"))
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_review_user"))
    private User user;

    @Column(name = "hotel_id", nullable = false)
    private Long hotelId;

    @Column(name = "room_id")
    private Long roomId;

    @Column(nullable = false)
    private Integer rating;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "helpful", nullable = false)
    private Integer helpful = 0;

    @Column(name = "unhelpful", nullable = false)
    private Integer unhelpful = 0;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "is_verified")
    private Boolean isVerified = true;

    public Review() {}

    public Review(Booking booking, User user, Long hotelId, Integer rating, String title, String content) {
        this.booking = booking;
        this.user = user;
        this.hotelId = hotelId;
        this.rating = rating;
        this.title = title;
        this.content = content;
        this.status = "PENDING";
        this.isVerified = true;
    }

    @PrePersist
    protected void onCreate() {
        super.setCreatedAt(LocalDateTime.now());
        super.setUpdatedAt(LocalDateTime.now());
        if (status == null) {
            status = "PENDING";
        }
        if (helpful == null) {
            helpful = 0;
        }
        if (unhelpful == null) {
            unhelpful = 0;
        }
        if (isVerified == null) {
            isVerified = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        super.setUpdatedAt(LocalDateTime.now());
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
     * Increments helpful count.
     */
    public void markAsHelpful() {
        this.helpful = (this.helpful == null ? 0 : this.helpful) + 1;
    }

    /**
     * Increments unhelpful count.
     */
    public void markAsUnhelpful() {
        this.unhelpful = (this.unhelpful == null ? 0 : this.unhelpful) + 1;
    }

    // Getters and Setters
    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public void setHotelId(Long hotelId) {
        this.hotelId = hotelId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getHelpful() {
        return helpful;
    }

    public void setHelpful(Integer helpful) {
        this.helpful = helpful;
    }

    public Integer getUnhelpful() {
        return unhelpful;
    }

    public void setUnhelpful(Integer unhelpful) {
        this.unhelpful = unhelpful;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }
}