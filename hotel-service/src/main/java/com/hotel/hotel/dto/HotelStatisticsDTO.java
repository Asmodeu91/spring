package com.hotel.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for hotel statistics and occupancy information.
 *
 * This DTO aggregates statistics about hotel performance including occupancy
 * rates, booking information, and room utilization metrics.
 *
 * Args:
 *     hotelId: ID of the hotel
 *     hotelName: Name of the hotel
 *     totalRooms: Total number of rooms in the hotel
 *     availableRooms: Number of currently available rooms
 *     occupancyRate: Percentage of booked rooms
 *     totalBookings: Total number of bookings
 *     confirmedBookings: Number of confirmed bookings
 *     cancelledBookings: Number of cancelled bookings
 *     averageBookingPrice: Average price per booking
 *     mostBookedRoom: ID of the most frequently booked room
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelStatisticsDTO {

    private Long hotelId;
    private String hotelName;
    private Long totalRooms;
    private Long availableRooms;
    private Double occupancyRate;
    private Long totalBookings;
    private Long confirmedBookings;
    private Long cancelledBookings;
    private Double averageBookingPrice;
    private Long mostBookedRoom;
    private Long mostPopularRoomId;
    private String mostPopularRoomNumber;
    private Long mostPopularRoomBookings;
    private Long leastPopularRoomId;
    private String leastPopularRoomNumber;
    private Long leastPopularRoomBookings;
    private Long bookingsInPeriod;
    private Long totalHotels;
    private java.util.List<String> mostPopularRooms;
}
