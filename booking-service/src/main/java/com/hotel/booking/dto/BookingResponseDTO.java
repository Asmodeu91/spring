package com.hotel.booking.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Booking response")
public class BookingResponseDTO {

    @Schema(description = "Booking ID", example = "1")
    private Long id;

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "Username", example = "john_doe")
    private String username;

    @Schema(description = "Room ID", example = "101")
    private Long roomId;

    @Schema(description = "Hotel ID", example = "1")
    private Long hotelId;

    @Schema(description = "Hotel name", example = "Grand Hotel")
    private String hotelName;

    @Schema(description = "Room number", example = "101")
    private String roomNumber;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Start date", example = "2024-12-20")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "End date", example = "2024-12-25")
    private LocalDate endDate;

    @Schema(description = "Booking status", example = "CONFIRMED")
    private String status;

    @Schema(description = "Correlation ID for idempotency", example = "123e4567-e89b-12d3-a456-426614174000")
    private String correlationId;

    @Schema(description = "Total price", example = "500.00")
    private Double totalPrice;

    @Schema(description = "Currency", example = "USD")
    private String currency;

    @Schema(description = "Number of guests", example = "2")
    private Integer guestCount;

    @Schema(description = "Special requests", example = "Non-smoking room")
    private String specialRequests;

    @Schema(description = "Duration in days", example = "5")
    private Long durationDays;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Created at timestamp")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Confirmed at timestamp")
    private LocalDateTime confirmedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Cancelled at timestamp")
    private LocalDateTime cancelledAt;

    @Schema(description = "Cancellation reason")
    private String cancellationReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "Updated at timestamp")
    private LocalDateTime updatedAt;
}