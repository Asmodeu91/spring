package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Hotel entity representing a hotel in the system.
 *
 * Args:
 *     id: Unique identifier for the hotel
 *     name: Name of the hotel
 *     address: Physical address of the hotel
 *     description: Detailed description of the hotel
 *     city: City where the hotel is located
 *     country: Country where the hotel is located
 *     phoneNumber: Contact phone number
 *     email: Contact email address
 *     rating: Hotel rating (0-5)
 *     totalRooms: Total number of rooms in the hotel
 *     availableRooms: Number of available rooms
 *     createdAt: Timestamp when the hotel was created
 *     updatedAt: Timestamp when the hotel was last updated
 *     isActive: Whether the hotel is active
 *     version: Optimistic lock version
 */
@Entity
@Table(name = "hotels", indexes = {
        @Index(name = "idx_hotel_name", columnList = "name"),
        @Index(name = "idx_hotel_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 500)
    private String address;

    @Column(length = 1000)
    private String description;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "rating")
    private Double rating;

    @Column(name = "total_rooms")
    private Integer totalRooms = 0;

    @Column(name = "available_rooms")
    private Integer availableRooms = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Version
    private Long version;

    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Room> rooms = new ArrayList<>();

    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Image> images = new ArrayList<>();

    /**
     * Called before persisting a new hotel entity.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.totalRooms == null) {
            this.totalRooms = 0;
        }
        if (this.availableRooms == null) {
            this.availableRooms = 0;
        }
    }

    /**
     * Called before updating an existing hotel entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Gets the list of rooms in this hotel.
     *
     * Returns:
     *     List<Room>: list of rooms
     */
    public List<Room> getRooms() {
        return rooms;
    }

    /**
     * Sets the list of rooms for this hotel.
     *
     * Args:
     *     rooms: list of rooms to set
     */
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    /**
     * Gets the list of reviews for this hotel.
     *
     * Returns:
     *     List<Review>: list of reviews
     */
    public List<Review> getReviews() {
        return reviews;
    }

    /**
     * Sets the list of reviews for this hotel.
     *
     * Args:
     *     reviews: list of reviews to set
     */
    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    /**
     * Gets the list of images for this hotel.
     *
     * Returns:
     *     List<Image>: list of images
     */
    public List<Image> getImages() {
        return images;
    }

    /**
     * Sets the list of images for this hotel.
     *
     * Args:
     *     images: list of images to set
     */
    public void setImages(List<Image> images) {
        this.images = images;
    }
}
