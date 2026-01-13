package com.hotel.hotel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.hotel.dto.HotelDTO;
import com.hotel.hotel.dto.HotelStatisticsDTO;
import com.hotel.hotel.exception.ResourceNotFoundException;
import com.hotel.hotel.service.HotelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for HotelController.
 *
 * Tests cover:
 * - Retrieving hotels and rooms
 * - Getting availability information
 * - Retrieving statistics
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("HotelController Integration Tests")
class HotelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HotelService hotelService;

    private HotelDTO hotelDTO;

    @BeforeEach
    void setUp() {
        hotelDTO = HotelDTO.builder()
                .id(1L)
                .name("Grand Hotel")
                .address("123 Main Street")
                .build();
    }

    @Test
    @DisplayName("Should get all hotels")
    void testGetAllHotels() throws Exception {
        // Given
        when(hotelService.getAllHotels()).thenReturn(Arrays.asList(hotelDTO));

        // When & Then
        mockMvc.perform(get("/api/hotels")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Grand Hotel"));
    }

    @Test
    @DisplayName("Should get hotel by ID")
    void testGetHotelById() throws Exception {
        // Given
        when(hotelService.getHotelById(1L)).thenReturn(hotelDTO);

        // When & Then
        mockMvc.perform(get("/api/hotels/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Grand Hotel"));
    }

    @Test
    @DisplayName("Should return 404 when hotel not found")
    void testGetHotelNotFound() throws Exception {
        // Given
        when(hotelService.getHotelById(999L))
                .thenThrow(new ResourceNotFoundException("Hotel not found"));

        // When & Then
        mockMvc.perform(get("/api/hotels/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get available rooms for date range")
    void testGetAvailableRooms() throws Exception {
        // Given
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(hotelService.getAvailableRooms(1L, startDate, endDate))
                .thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/hotels/1/available-rooms")
                .param("startDate", startDate.toString())
                .param("endDate", endDate.toString())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should get hotel statistics")
    void testGetStatistics() throws Exception {
        // Given
        HotelStatisticsDTO stats = HotelStatisticsDTO.builder()
                .hotelId(1L)
                .hotelName("Grand Hotel")
                .totalRooms(50L)
                .availableRooms(40L)
                .occupancyRate(20.0)
                .build();

        when(hotelService.getStatistics(1L, null, null)).thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/api/hotels/1/statistics")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hotelId").value(1L))
                .andExpect(jsonPath("$.totalRooms").value(50L))
                .andExpect(jsonPath("$.occupancyRate").value(20.0));
    }

    @Test
    @DisplayName("Should get recommended rooms")
    void testGetRecommendedRooms() throws Exception {
        // Given
        when(hotelService.getRecommendedRooms()).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/hotels/recommended-rooms")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}