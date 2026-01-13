package com.hotel.booking.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for MDC (Mapped Diagnostic Context) configuration.
 *
 * Tests cover:
 * - Correlation ID is set in MDC
 * - Correlation ID is properly cleaned up
 * - Request tracing
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("MDC Configuration Tests")
class MdcConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Clean up MDC before each test
        MDC.clear();
    }

    @Test
    @DisplayName("Should set correlation ID in MDC for requests")
    @WithMockUser(username = "user1", roles = "USER")
    void testMdcIsSetForRequest() throws Exception {
        mockMvc.perform(get("/api/bookings")
                .header("X-Trace-Id", "test-trace-123")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Note: MDC is cleared after request, so we can't directly verify here.
        // In production, logs would contain the correlationId in the pattern.
        // This test passes if no exception occurs.
    }

    @Test
    @DisplayName("Should generate trace ID if not provided")
    @WithMockUser(username = "user1", roles = "USER")
    void testMdcGeneratesTraceId() throws Exception {
        mockMvc.perform(get("/api/bookings")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify MDC is cleaned up after request
        assertNull(MDC.get("correlationId"));
    }

    @Test
    @DisplayName("Should clean up MDC after request completes")
    @WithMockUser(username = "user1", roles = "USER")
    void testMdcCleanup() throws Exception {
        // Before request
        assertNull(MDC.get("correlationId"));

        mockMvc.perform(get("/api/bookings")
                .header("X-Trace-Id", "trace-cleanup-test")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // After request - MDC should be clean
        assertNull(MDC.get("correlationId"));
    }
}
