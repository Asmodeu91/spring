package com.hotel.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Booking statistics")
public class BookingStatisticsDTO {

    @Schema(description = "Total number of bookings", example = "50")
    private Long totalBookings;

    @Schema(description = "Number of confirmed bookings", example = "35")
    private Long confirmedBookings;

    @Schema(description = "Number of pending bookings", example = "5")
    private Long pendingBookings;

    @Schema(description = "Number of cancelled bookings", example = "10")
    private Long cancelledBookings;

    @Schema(description = "Number of completed bookings", example = "25")
    private Long completedBookings;

    @Schema(description = "Success rate percentage", example = "70.0")
    private Double successRate;

    @Schema(description = "Average booking duration in days", example = "3.5")
    private Double averageDuration;

    @Schema(description = "Total revenue", example = "25000.00")
    private Double totalRevenue;

    @Schema(description = "Average booking value", example = "500.00")
    private Double averageBookingValue;

    @Schema(description = "Most popular month", example = "July")
    private String mostPopularMonth;

    @Schema(description = "Most booked room type", example = "DELUXE")
    private String mostBookedRoomType;

    @Schema(description = "Number of future bookings", example = "10")
    private Long futureBookings;

    @Schema(description = "Total spent", example = "15000.00")
    private Double totalSpent;

    @Schema(description = "Average booking cost", example = "300.00")
    private Double averageBookingCost;
}