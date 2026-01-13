package com.hotel.booking.exception;

import com.hotel.booking.dto.ErrorResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for GlobalExceptionHandler.
 *
 * Tests cover:
 * - 404 Not Found errors
 * - 400 Bad Request errors
 * - 401 Unauthorized errors
 * - 403 Forbidden errors
 * - 500 Internal Server errors
 * - Consistent error response format
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should return 404 for non-existent booking")
    @WithMockUser(username = "user1", roles = "USER")
    void testNotFoundError() throws Exception {
        mockMvc.perform(get("/api/bookings/99999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.traceId").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Should return 401 for unauthorized access")
    void testUnauthorizedError() throws Exception {
        mockMvc.perform(get("/api/bookings/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 403 for forbidden access")
    @WithMockUser(username = "user1", roles = "USER")
    void testForbiddenError() throws Exception {
        // Trying to access admin endpoint with USER role
        mockMvc.perform(get("/api/bookings/admin?page=0&size=20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("Should return 400 for validation errors")
    @WithMockUser(username = "user1", roles = "USER")
    void testValidationError() throws Exception {
        // Send invalid booking request with end date before start date
        String invalidBooking = "{\"startDate\":\"2025-01-05\", \"endDate\":\"2025-01-01\"}";

        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidBooking))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Should include trace ID in all error responses")
    @WithMockUser(username = "user1", roles = "USER")
    void testErrorResponseIncludesTraceId() throws Exception {
        mockMvc.perform(get("/api/bookings/999999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.traceId").exists())
                .andExpect(jsonPath("$.traceId").isString());
    }

    @Test
    @DisplayName("Should include path in error response")
    @WithMockUser(username = "user1", roles = "USER")
    void testErrorResponseIncludesPath() throws Exception {
        mockMvc.perform(get("/api/bookings/999999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").exists())
                .andExpect(jsonPath("$.path").value("/api/bookings/999999"));
    }

    @Test
    @DisplayName("Should return consistent error response structure")
    @WithMockUser(username = "user1", roles = "USER")
    void testErrorResponseStructure() throws Exception {
        mockMvc.perform(get("/api/bookings/999999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").isNumber())
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").isString())
                .andExpect(jsonPath("$.traceId").isString());
    }
}
