package com.hotel.hotel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * SeasonalPrice entity representing seasonal pricing for rooms.
 *
 * This entity maintains seasonal pricing adjustments for rooms during
 * different periods (peak season, low season, holidays, etc.).
 *
 * Args:
 *     id: Unique identifier for the seasonal price
 *     room: Reference to the room this price applies to
 *     season: Season name (HIGH, MEDIUM, LOW, HOLIDAY, WEEKEND)
 *     basePrice: Base price for this season
 *     discount: Discount percentage (0-100)
 *     discountedPrice: Price after discount
 *     startDate: Start date for this season
 *     endDate: End date for this season
 *     minStay: Minimum stay requirement in nights
 *     maxStay: Maximum stay allowance in nights
 *     isActive: Whether this seasonal price is active
 *     createdAt: Creation timestamp
 *     updatedAt: Update timestamp
 */
@Entity
@Table(name = "seasonal_prices", indexes = {
        @Index(name = "idx_seasonal_room_id", columnList = "room_id"),
        @Index(name = "idx_seasonal_season", columnList = "season"),
        @Index(name = "idx_seasonal_dates", columnList = "start_date, end_date"),
        @Index(name = "idx_seasonal_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeasonalPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_seasonal_room"))
    private Room room;

    @Column(nullable = false, length = 50)
    private String season; // HIGH, MEDIUM, LOW, HOLIDAY, WEEKEND

    @Column(name = "base_price", nullable = false)
    private Double basePrice;

    @Column(name = "discount")
    private Double discount = 0.0; // 0-100%

    @Column(name = "discounted_price")
    private Double discountedPrice;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "min_stay")
    private Integer minStay = 1;

    @Column(name = "max_stay")
    private Integer maxStay;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    /**
     * Called before persisting a new seasonal price entity.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.discount == null) {
            this.discount = 0.0;
        }
        if (this.minStay == null) {
            this.minStay = 1;
        }
        calculateDiscountedPrice();
    }

    /**
     * Called before updating an existing seasonal price entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        calculateDiscountedPrice();
    }

    /**
     * Calculates the discounted price based on base price and discount percentage.
     */
    private void calculateDiscountedPrice() {
        if (basePrice != null && discount != null && discount > 0) {
            this.discountedPrice = basePrice * (1 - (discount / 100.0));
        } else {
            this.discountedPrice = basePrice;
        }
    }

    /**
     * Checks if this seasonal price is currently active (within date range).
     *
     * Returns:
     *     boolean: true if current date is within start and end dates
     */
    public boolean isCurrentlyActive() {
        LocalDate today = LocalDate.now();
        return isActive && !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    /**
     * Checks if a stay duration meets the minimum stay requirement.
     *
     * Args:
     *     nights: Number of nights for the stay
     *
     * Returns:
     *     boolean: true if nights >= minStay
     */
    public boolean meetsMinStay(Integer nights) {
        return nights != null && nights >= (minStay != null ? minStay : 1);
    }

    /**
     * Checks if a stay duration meets the maximum stay allowance.
     *
     * Args:
     *     nights: Number of nights for the stay
     *
     * Returns:
     *     boolean: true if maxStay is null or nights <= maxStay
     */
    public boolean meetsMaxStay(Integer nights) {
        if (maxStay == null) {
            return true;
        }
        return nights != null && nights <= maxStay;
    }

    /**
     * Gets the effective price for this season.
     *
     * Returns:
     *     Double: discounted price if applied, otherwise base price
     */
    public Double getEffectivePrice() {
        return discountedPrice != null ? discountedPrice : basePrice;
    }
}