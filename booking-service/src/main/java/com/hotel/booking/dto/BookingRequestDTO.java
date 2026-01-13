package com.hotel.booking.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request for creating a booking")
public class BookingRequestDTO {

    @NotNull(message = "Room ID is required")
    @Schema(description = "Room ID to book", example = "1")
    private Long roomId;

    @NotNull(message = "Hotel ID is required")
    @Schema(description = "Hotel ID", example = "1")
    private Long hotelId;

    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Start date of booking", example = "2024-12-20")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "End date of booking", example = "2024-12-25")
    private LocalDate endDate;

    @Schema(description = "Auto select room based on availability", example = "false")
    private Boolean autoSelect = false;

    @Min(value = 1, message = "Guest count must be at least 1")
    @Max(value = 10, message = "Guest count cannot exceed 10")
    @Schema(description = "Number of guests", example = "2")
    private Integer guestCount = 1;

    @Schema(description = "Special requests", example = "Non-smoking room please")
    private String specialRequests;

    @Positive(message = "Total price must be positive")
    @Schema(description = "Total price for the booking", example = "500.00")
    private Double totalPrice;

    @Schema(description = "Currency code", example = "USD")
    private String currency = "USD";
}
