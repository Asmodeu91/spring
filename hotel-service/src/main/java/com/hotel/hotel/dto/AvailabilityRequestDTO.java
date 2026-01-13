package com.hotel.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Availability request DTO for room confirmation.
 *
 * @param correlationId booking correlation ID for idempotency
 * @param startDate check-in date
 * @param endDate check-out date
 * @param guestCount number of guests
 * @param bookingId booking ID
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailabilityRequestDTO {
    private String correlationId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long bookingId;
    private Integer guestCount;
}
