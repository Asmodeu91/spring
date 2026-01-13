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
 * Amenity entity representing hotel and room amenities.
 *
 * This entity maintains information about available amenities and services
 * provided by the hotel such as WiFi, gym, pool, etc.
 *
 * Args:
 *     id: Unique identifier for the amenity
 *     name: Amenity name
 *     description: Detailed description of the amenity
 *     type: Type of amenity (HOTEL, ROOM)
 *     category: Category (INTERNET, WELLNESS, ENTERTAINMENT, etc.)
 *     isActive: Whether amenity is active
 *     icon: Icon URL or identifier for the amenity
 *     createdAt: Creation timestamp
 *     updatedAt: Update timestamp
 */
@Entity
@Table(name = "amenities", indexes = {
        @Index(name = "idx_amenity_type", columnList = "type"),
        @Index(name = "idx_amenity_category", columnList = "category"),
        @Index(name = "idx_amenity_name", columnList = "name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Amenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 20)
    private String type; // HOTEL, ROOM

    @Column(nullable = false, length = 50)
    private String category; // INTERNET, WELLNESS, ENTERTAINMENT, PARKING, BREAKFAST, etc.

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "icon", length = 255)
    private String icon;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    @ManyToMany(mappedBy = "amenities", fetch = FetchType.LAZY)
    private List<Room> rooms = new ArrayList<>();

    /**
     * Called before persisting a new amenity entity.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
    }

    /**
     * Called before updating an existing amenity entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}