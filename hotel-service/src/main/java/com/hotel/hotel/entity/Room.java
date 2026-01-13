package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Room entity representing a hotel room in the system.
 *
 * This entity stores information about hotel rooms including their availability,
 * booking statistics, and temporary reservations.
 *
 * Args:
 *     id: Unique identifier for the room
 *     hotel: Reference to the hotel this room belongs to
 *     number: Room number (unique within hotel)
 *     type: Type of room (STANDARD, DELUXE, SUITE, etc.)
 *     price: Price per night
 *     capacity: Maximum number of guests
 *     available: Whether room is operational and available for booking
 *     timesBooked: Number of confirmed bookings for this room
 *     amenities: List of amenities available in this room
 *     seasonalPrices: List of seasonal pricing for this room
 *     createdAt: Timestamp when room was created
 *     updatedAt: Timestamp when room was last updated
 *     version: Optimistic lock version
 */
@Entity
@Table(name = "rooms", indexes = {
        @Index(name = "idx_room_hotel_id", columnList = "hotel_id"),
        @Index(name = "idx_room_available", columnList = "available"),
        @Index(name = "idx_room_times_booked", columnList = "times_booked")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_hotel"))
    private Hotel hotel;

    @Column(nullable = false, length = 50)
    private String number;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "description", length = 500)
    private String description;

    @Column(nullable = false)
    private Boolean available = true;

    @Column(name = "times_booked", nullable = false)
    private Long timesBooked = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Temporary lock for availability confirmation process
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "lock_correlation_id", length = 36)
    private String lockCorrelationId;

    @Version
    private Long version;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "room_amenities",
            joinColumns = @JoinColumn(name = "room_id", foreignKey = @ForeignKey(name = "fk_room_amenities_room")),
            inverseJoinColumns = @JoinColumn(name = "amenity_id", foreignKey = @ForeignKey(name = "fk_room_amenities_amenity"))
    )
    private List<Amenity> amenities = new ArrayList<>();

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SeasonalPrice> seasonalPrices = new ArrayList<>();

    /**
     * Called before persisting a new room entity.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.available == null) {
            this.available = true;
        }
        if (this.timesBooked == null) {
            this.timesBooked = 0L;
        }
    }

    /**
     * Called before updating an existing room entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Checks if the room is currently locked for availability confirmation.
     *
     * Returns:
     *     boolean: true if the room is locked and the lock has not expired
     */
    public boolean isLocked() {
        if (lockedUntil == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(lockedUntil);
    }

    /**
     * Increments the times booked counter.
     */
    public void incrementTimesBooked() {
        this.timesBooked = (this.timesBooked == null ? 0L : this.timesBooked) + 1;
    }

    /**
     * Gets the list of amenities for this room.
     *
     * Returns:
     *     List<Amenity>: list of amenities
     */
    public List<Amenity> getAmenities() {
        return amenities;
    }

    /**
     * Sets the list of amenities for this room.
     *
     * Args:
     *     amenities: list of amenities to set
     */
    public void setAmenities(List<Amenity> amenities) {
        this.amenities = amenities;
    }

    /**
     * Gets the list of seasonal prices for this room.
     *
     * Returns:
     *     List<SeasonalPrice>: list of seasonal prices
     */
    public List<SeasonalPrice> getSeasonalPrices() {
        return seasonalPrices;
    }

    /**
     * Sets the list of seasonal prices for this room.
     *
     * Args:
     *     seasonalPrices: list of seasonal prices to set
     */
    public void setSeasonalPrices(List<SeasonalPrice> seasonalPrices) {
        this.seasonalPrices = seasonalPrices;
    }
}
