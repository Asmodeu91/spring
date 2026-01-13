package com.hotel.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.exception.ResourceNotFoundException;
import com.hotel.booking.service.BookingServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for BookingController.
 *
 * Tests cover:
 * - Creating bookings with authentication
 * - Retrieving bookings
 * - Cancelling bookings
 * - Authorization and access control
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("BookingController Integration Tests")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingServiceInterface bookingService;

    private BookingRequestDTO bookingRequest;
    private BookingResponseDTO bookingResponse;

    @BeforeEach
    void setUp() {
        bookingRequest = BookingRequestDTO.builder()
                .roomId(100L)
                .hotelId(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .guestCount(2)
                .totalPrice(500.0)
                .currency("USD")
                .build();

        bookingResponse = BookingResponseDTO.builder()
                .id(1L)
                .userId(1L)
                .roomId(100L)
                .hotelId(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .status("CONFIRMED")
                .totalPrice(500.0)
                .currency("USD")
                .guestCount(2)
                .durationDays(4L)
                .confirmedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create booking with valid request and JWT token")
    @WithMockUser(username = "testuser", roles = "USER")
    void testCreateBookingSuccess() throws Exception {
        // Given
        when(bookingService.createBooking(any(BookingRequestDTO.class), anyString(), anyString()))
                .thenReturn(bookingResponse);

        // When & Then
        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bookingRequest))
                .header("X-Idempotency-Key", "test-key-123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalPrice").value(500.0));
    }

    @Test
    @DisplayName("Should return 401 when creating booking without authentication")
    void testCreateBookingWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bookingRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should retrieve booking with valid ID")
    @WithMockUser(username = "testuser", roles = "USER")
    void testGetBookingSuccess() throws Exception {
        // Given
        when(bookingService.getBooking(1L, "testuser"))
                .thenReturn(bookingResponse);

        // When & Then
        mockMvc.perform(get("/api/bookings/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Should return 404 when booking not found")
    @WithMockUser(username = "testuser", roles = "USER")
    void testGetBookingNotFound() throws Exception {
        // Given
        when(bookingService.getBooking(999L, "testuser"))
                .thenThrow(new ResourceNotFoundException("Booking not found"));

        // When & Then
        mockMvc.perform(get("/api/bookings/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("Should cancel booking successfully")
    @WithMockUser(username = "testuser", roles = "USER")
    void testCancelBookingSuccess() throws Exception {
        // Given
        BookingResponseDTO cancelledResponse = BookingResponseDTO.builder()
                .id(1L)
                .userId(1L)
                .status("CANCELLED")
                .build();

        when(bookingService.cancelBooking(1L, "testuser", "Changed plans"))
                .thenReturn(cancelledResponse);

        // When & Then
        mockMvc.perform(delete("/api/bookings/1")
                .param("reason", "Changed plans")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("Should get user bookings list")
    @WithMockUser(username = "testuser", roles = "USER")
    void testGetUserBookings() throws Exception {
        // Given
        when(bookingService.getUserBookings("testuser"))
                .thenReturn(Collections.singletonList(bookingResponse));

        // When & Then
        mockMvc.perform(get("/api/bookings/my")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Should return 400 for invalid booking request")
    @WithMockUser(username = "testuser", roles = "USER")
    void testCreateBookingWithInvalidData() throws Exception {
        // Given
        BookingRequestDTO invalidRequest = BookingRequestDTO.builder()
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(1))  // Invalid: end before start
                .build();

        // When & Then
        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}