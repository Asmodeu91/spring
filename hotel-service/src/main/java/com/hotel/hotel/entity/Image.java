package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Image entity representing images of hotels and rooms.
 *
 * This entity maintains references to images stored in cloud storage or
 * local file system for hotels and rooms.
 *
 * Args:
 *     id: Unique identifier for the image
 *     hotel: Reference to the associated hotel
 *     room: Reference to the associated room (optional)
 *     url: URL or path to the image
 *     alt: Alternative text for the image
 *     caption: Image caption
 *     type: Image type (MAIN, GALLERY, AMENITY, ROOM_VIEW)
 *     order: Display order for gallery images
 *     isActive: Whether image is active
 *     uploadedAt: Upload timestamp
 *     updatedAt: Last update timestamp
 */
@Entity
@Table(name = "images", indexes = {
        @Index(name = "idx_image_hotel_id", columnList = "hotel_id"),
        @Index(name = "idx_image_room_id", columnList = "room_id"),
        @Index(name = "idx_image_type", columnList = "type"),
        @Index(name = "idx_image_order", columnList = "order")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", foreignKey = @ForeignKey(name = "fk_image_hotel"))
    private Hotel hotel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", foreignKey = @ForeignKey(name = "fk_image_room"))
    private Room room;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(name = "alt", length = 500)
    private String alt;

    @Column(name = "caption", length = 500)
    private String caption;

    @Column(nullable = false, length = 50)
    private String type; // MAIN, GALLERY, AMENITY, ROOM_VIEW

    @Column(name = "order", nullable = false)
    private Integer order = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "mime_type", length = 50)
    private String mimeType;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    /**
     * Called before persisting a new image entity.
     */
    @PrePersist
    protected void onCreate() {
        this.uploadedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.order == null) {
            this.order = 0;
        }
    }

    /**
     * Called before updating an existing image entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Checks if this is the main image.
     *
     * Returns:
     *     boolean: true if type is MAIN
     */
    public boolean isMainImage() {
        return "MAIN".equals(type);
    }
}