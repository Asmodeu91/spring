package com.hotel.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailabilityRequestDTO {
    private String correlationId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer guestCount;
    private Long bookingId;
}
