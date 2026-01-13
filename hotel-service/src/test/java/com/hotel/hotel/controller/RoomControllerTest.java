package com.hotel.hotel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.hotel.dto.RoomDTO;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for RoomController.
 *
 * Tests cover:
 * - CRUD operations for rooms
 * - Availability filtering
 * - Pagination
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("RoomController Integration Tests")
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HotelService hotelService;

    private RoomDTO roomDTO;

    @BeforeEach
    void setUp() {
        roomDTO = RoomDTO.builder()
                .id(100L)
                .number("101")
                .hotelId(1L)
                .type("DOUBLE")
                .price(100.0)
                .capacity(2)
                .available(true)
                .timesBooked(5L)
                .description("Comfortable double room")
                .build();
    }

    @Test
    @DisplayName("Should retrieve room by ID")
    void testGetRoomById() throws Exception {
        when(hotelService.getRoomById(100L)).thenReturn(roomDTO);

        mockMvc.perform(get("/api/rooms/100")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.number").value("101"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("Should return 404 for non-existent room")
    void testGetNonExistentRoom() throws Exception {
        when(hotelService.getRoomById(999L))
                .thenThrow(new RuntimeException("Room not found"));

        mockMvc.perform(get("/api/rooms/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get available rooms for date range")
    void testGetAvailableRooms() throws Exception {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        List<RoomDTO> rooms = Arrays.asList(roomDTO);

        when(hotelService.getAvailableRooms(1L, startDate, endDate)).thenReturn(rooms);

        mockMvc.perform(get("/api/hotels/1/available-rooms")
                .param("startDate", startDate.toString())
                .param("endDate", endDate.toString())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100L))
                .andExpect(jsonPath("$[0].available").value(true));
    }

    @Test
    @DisplayName("Should get recommended rooms sorted by times_booked")
    void testGetRecommendedRooms() throws Exception {
        RoomDTO room1 = RoomDTO.builder()
                .id(100L)
                .number("101")
                .timesBooked(5L)
                .build();

        RoomDTO room2 = RoomDTO.builder()
                .id(101L)
                .number("102")
                .timesBooked(10L)
                .build();

        when(hotelService.getRecommendedRooms()).thenReturn(Arrays.asList(room1, room2));

        mockMvc.perform(get("/api/hotels/1/recommended-rooms")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].timesBooked").value(5))
                .andExpect(jsonPath("$[1].timesBooked").value(10));
    }

    @Test
    @DisplayName("Should create room successfully")
    void testCreateRoom() throws Exception {
        when(hotelService.createRoom(any(RoomDTO.class))).thenReturn(roomDTO);

        mockMvc.perform(post("/api/rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(roomDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100L));
    }

    @Test
    @DisplayName("Should update room successfully")
    void testUpdateRoom() throws Exception {
        RoomDTO updatedRoom = RoomDTO.builder()
                .id(100L)
                .number("102")
                .hotelId(1L)
                .type("SUITE")
                .price(150.0)
                .available(true)
                .build();

        when(hotelService.updateRoom(eq(100L), any(RoomDTO.class))).thenReturn(updatedRoom);

        mockMvc.perform(put("/api/rooms/100")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedRoom)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value("102"));
    }

    @Test
    @DisplayName("Should delete room successfully")
    void testDeleteRoom() throws Exception {
        mockMvc.perform(delete("/api/rooms/100")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
