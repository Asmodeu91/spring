package com.hotel.booking.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Standard error response DTO for API errors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Error response")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "400")
    private Integer status;

    @Schema(description = "Error type", example = "Bad Request")
    private String error;

    @Schema(description = "Error message", example = "Invalid booking dates")
    private String message;

    @Schema(description = "Timestamp of error")
    private LocalDateTime timestamp;

    @Schema(description = "Request path", example = "/api/bookings")
    private String path;

    @Schema(description = "Unique trace ID for request tracking")
    private String traceId;

    @Schema(description = "Validation error details by field")
    private Map<String, String> fieldErrors;

    @Schema(description = "Additional error details")
    private Map<String, Object> details;

    /**
     * Create error response with basic info.
     */
    public ErrorResponse(Integer status, String error, String message) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}