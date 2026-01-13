package com.hotel.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Authorization tests for BookingController.
 *
 * Tests cover:
 * - Role-based access control
 * - User can only access own bookings
 * - Admin can access all bookings
 * - 401/403 error codes
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("BookingController Authorization Tests")
class BookingControllerAuthTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingServiceInterface bookingService;

    private BookingResponseDTO bookingResponse;

    @BeforeEach
    void setUp() {
        bookingResponse = BookingResponseDTO.builder()
                .id(1L)
                .userId(1L)
                .roomId(100L)
                .hotelId(1L)
                .status("CONFIRMED")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .totalPrice(500.0)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should return 401 when accessing protected endpoint without authentication")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/bookings/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should allow USER role to access own bookings")
    @WithMockUser(username = "user1", roles = "USER")
    void testUserAccessOwnBooking() throws Exception {
        when(bookingService.getBooking(1L, "user1")).thenReturn(bookingResponse);

        mockMvc.perform(get("/api/bookings/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("Should allow ADMIN role to access any booking")
    @WithMockUser(username = "admin1", roles = "ADMIN")
    void testAdminAccessAnyBooking() throws Exception {
        when(bookingService.getBooking(1L, "admin1")).thenReturn(bookingResponse);

        mockMvc.perform(get("/api/bookings/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 403 when user tries to access other user's booking")
    @WithMockUser(username = "user2", roles = "USER")
    void testUserAccessOtherBooking() throws Exception {
        when(bookingService.getBooking(1L, "user2"))
                .thenThrow(new IllegalAccessError("Access denied"));

        mockMvc.perform(get("/api/bookings/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should require ADMIN role for admin endpoints")
    @WithMockUser(username = "user1", roles = "USER")
    void testUserCannotAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/bookings/admin?page=0&size=20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should allow ADMIN to list all bookings")
    @WithMockUser(username = "admin1", roles = "ADMIN")
    void testAdminCanAccessAllBookings() throws Exception {
        mockMvc.perform(get("/api/bookings/admin?page=0&size=20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should allow creating booking with USER role")
    @WithMockUser(username = "user1", roles = "USER")
    void testUserCanCreateBooking() throws Exception {
        BookingRequestDTO request = BookingRequestDTO.builder()
                .roomId(100L)
                .hotelId(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .build();

        when(bookingService.createBooking(any(), anyString(), anyString()))
                .thenReturn(bookingResponse);

        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should require authentication for creating booking")
    void testCreateBookingRequiresAuth() throws Exception {
        BookingRequestDTO request = BookingRequestDTO.builder()
                .roomId(100L)
                .hotelId(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .build();

        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
