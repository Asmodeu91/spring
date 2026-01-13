package com.hotel.booking.controller;

import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.service.BookingServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for booking filtering functionality.
 *
 * Tests cover:
 * - Filter by status
 * - Filter by date range
 * - Filter by hotel
 * - Pagination
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("BookingController Filter Tests")
class BookingControllerFiltersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingServiceInterface bookingService;

    private List<BookingResponseDTO> testBookings;

    @BeforeEach
    void setUp() {
        LocalDate now = LocalDate.now();
        
        BookingResponseDTO booking1 = BookingResponseDTO.builder()
                .id(1L)
                .userId(1L)
                .hotelId(1L)
                .status("CONFIRMED")
                .startDate(now.plusDays(1))
                .endDate(now.plusDays(5))
                .totalPrice(500.0)
                .createdAt(LocalDateTime.now())
                .build();

        BookingResponseDTO booking2 = BookingResponseDTO.builder()
                .id(2L)
                .userId(1L)
                .hotelId(2L)
                .status("PENDING")
                .startDate(now.plusDays(10))
                .endDate(now.plusDays(15))
                .totalPrice(300.0)
                .createdAt(LocalDateTime.now())
                .build();

        BookingResponseDTO booking3 = BookingResponseDTO.builder()
                .id(3L)
                .userId(1L)
                .hotelId(1L)
                .status("CANCELLED")
                .startDate(now.minusDays(5))
                .endDate(now.minusDays(1))
                .totalPrice(200.0)
                .createdAt(LocalDateTime.now())
                .build();

        testBookings = Arrays.asList(booking1, booking2, booking3);
    }

    @Test
    @DisplayName("Should filter bookings by status")
    @WithMockUser(username = "user1", roles = "USER")
    void testFilterByStatus() throws Exception {
        LocalDate now = LocalDate.now();
        Page<BookingResponseDTO> page = new PageImpl<>(
                Arrays.asList(testBookings.get(0)),
                PageRequest.of(0, 20),
                1
        );

        when(bookingService.getUserBookingsWithFilters(
                eq("user1"),
                eq("CONFIRMED"),
                isNull(),
                isNull(),
                isNull(),
                any()
        )).thenReturn(page);

        mockMvc.perform(get("/api/bookings")
                .param("status", "CONFIRMED")
                .param("page", "0")
                .param("size", "20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("Should filter bookings by date range")
    @WithMockUser(username = "user1", roles = "USER")
    void testFilterByDateRange() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        
        Page<BookingResponseDTO> page = new PageImpl<>(
                Arrays.asList(testBookings.get(0)),
                PageRequest.of(0, 20),
                1
        );

        when(bookingService.getUserBookingsWithFilters(
                eq("user1"),
                isNull(),
                eq(startDate),
                eq(endDate),
                isNull(),
                any()
        )).thenReturn(page);

        mockMvc.perform(get("/api/bookings")
                .param("startDate", startDate.toString())
                .param("endDate", endDate.toString())
                .param("page", "0")
                .param("size", "20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("Should filter bookings by hotel")
    @WithMockUser(username = "user1", roles = "USER")
    void testFilterByHotel() throws Exception {
        Page<BookingResponseDTO> page = new PageImpl<>(
                Arrays.asList(testBookings.get(0), testBookings.get(2)),
                PageRequest.of(0, 20),
                2
        );

        when(bookingService.getUserBookingsWithFilters(
                eq("user1"),
                isNull(),
                isNull(),
                isNull(),
                eq(1L),
                any()
        )).thenReturn(page);

        mockMvc.perform(get("/api/bookings")
                .param("hotelId", "1")
                .param("page", "0")
                .param("size", "20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    @DisplayName("Should support pagination")
    @WithMockUser(username = "user1", roles = "USER")
    void testPagination() throws Exception {
        Page<BookingResponseDTO> page1 = new PageImpl<>(
                Arrays.asList(testBookings.get(0), testBookings.get(1)),
                PageRequest.of(0, 2),
                3
        );

        when(bookingService.getUserBookingsWithFilters(
                eq("user1"),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any()
        )).thenReturn(page1);

        mockMvc.perform(get("/api/bookings")
                .param("page", "0")
                .param("size", "2")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @DisplayName("Should combine multiple filters")
    @WithMockUser(username = "user1", roles = "USER")
    void testMultipleFilters() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        Page<BookingResponseDTO> page = new PageImpl<>(
                Arrays.asList(testBookings.get(0)),
                PageRequest.of(0, 20),
                1
        );

        when(bookingService.getUserBookingsWithFilters(
                eq("user1"),
                eq("CONFIRMED"),
                eq(startDate),
                isNull(),
                eq(1L),
                any()
        )).thenReturn(page);

        mockMvc.perform(get("/api/bookings")
                .param("status", "CONFIRMED")
                .param("startDate", startDate.toString())
                .param("hotelId", "1")
                .param("page", "0")
                .param("size", "20")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].status").value("CONFIRMED"));
    }
}
