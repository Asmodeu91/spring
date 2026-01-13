package com.hotel.hotel.controller.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.hotel.dto.AvailabilityRequestDTO;
import com.hotel.hotel.dto.RoomAvailabilityDTO;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for RoomInternalController.
 *
 * Tests cover:
 * - Confirm availability endpoint (Booking Service -> Hotel Service)
 * - Release room endpoint (compensation)
 * - Finalize booking endpoint (two-step saga)
 * - Increment times booked endpoint (popularity tracking)
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("RoomInternalController Integration Tests")
class RoomInternalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HotelService hotelService;

    private AvailabilityRequestDTO availabilityRequest;
    private String correlationId;

    @BeforeEach
    void setUp() {
        correlationId = UUID.randomUUID().toString();
        availabilityRequest = new AvailabilityRequestDTO();
        availabilityRequest.setCorrelationId(correlationId);
        availabilityRequest.setStartDate(LocalDate.now().plusDays(1));
        availabilityRequest.setEndDate(LocalDate.now().plusDays(5));
        availabilityRequest.setGuestCount(2);
        availabilityRequest.setBookingId(1L);
    }

    @Test
    @DisplayName("Should confirm availability successfully")
    void testConfirmAvailabilitySuccess() throws Exception {
        RoomAvailabilityDTO response = new RoomAvailabilityDTO(true, "Available", correlationId);

        when(hotelService.confirmAvailability(eq(100L), any(AvailabilityRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/internal/rooms/100/confirm-availability")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(availabilityRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isAvailable").value(true))
                .andExpect(jsonPath("$.message").value("Available"))
                .andExpect(jsonPath("$.correlationId").value(correlationId));
    }

    @Test
    @DisplayName("Should return 409 when room not available")
    void testConfirmAvailabilityConflict() throws Exception {
        when(hotelService.confirmAvailability(eq(100L), any(AvailabilityRequestDTO.class)))
                .thenThrow(new RuntimeException("Room already booked"));

        mockMvc.perform(post("/internal/rooms/100/confirm-availability")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(availabilityRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.isAvailable").value(false));
    }

    @Test
    @DisplayName("Should finalize booking successfully")
    void testFinalizeBookingSuccess() throws Exception {
        doNothing().when(hotelService).finalizeBooking(100L, correlationId);

        mockMvc.perform(post("/internal/rooms/100/finalize")
                .param("correlationId", correlationId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(hotelService).finalizeBooking(100L, correlationId);
    }

    @Test
    @DisplayName("Should return 409 when finalize fails")
    void testFinalizeBookingConflict() throws Exception {
        doThrow(new RuntimeException("Finalization failed"))
                .when(hotelService).finalizeBooking(100L, correlationId);

        mockMvc.perform(post("/internal/rooms/100/finalize")
                .param("correlationId", correlationId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should release room successfully (compensation)")
    void testReleaseRoomSuccess() throws Exception {
        doNothing().when(hotelService).releaseRoom(100L, correlationId);

        mockMvc.perform(post("/internal/rooms/100/release")
                .param("correlationId", correlationId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(hotelService).releaseRoom(100L, correlationId);
    }

    @Test
    @DisplayName("Should return 500 when release fails")
    void testReleaseRoomError() throws Exception {
        doThrow(new RuntimeException("Release failed"))
                .when(hotelService).releaseRoom(100L, correlationId);

        mockMvc.perform(post("/internal/rooms/100/release")
                .param("correlationId", correlationId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Should increment times booked successfully")
    void testIncrementTimesBookedSuccess() throws Exception {
        doNothing().when(hotelService).incrementTimesBooked(100L);

        mockMvc.perform(post("/internal/rooms/100/increment-times-booked")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(hotelService).incrementTimesBooked(100L);
    }

    @Test
    @DisplayName("Should return 500 when increment fails")
    void testIncrementTimesBookedError() throws Exception {
        doThrow(new RuntimeException("Increment failed"))
                .when(hotelService).incrementTimesBooked(100L);

        mockMvc.perform(post("/internal/rooms/100/increment-times-booked")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Should handle full saga: confirm -> finalize -> increment")
    void testFullSagaFlow() throws Exception {
        RoomAvailabilityDTO confirmResponse = new RoomAvailabilityDTO(true, "Available", correlationId);

        when(hotelService.confirmAvailability(eq(100L), any(AvailabilityRequestDTO.class)))
                .thenReturn(confirmResponse);
        doNothing().when(hotelService).finalizeBooking(100L, correlationId);
        doNothing().when(hotelService).incrementTimesBooked(100L);

        // Step 1: Confirm
        mockMvc.perform(post("/internal/rooms/100/confirm-availability")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(availabilityRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isAvailable").value(true));

        // Step 2: Finalize
        mockMvc.perform(post("/internal/rooms/100/finalize")
                .param("correlationId", correlationId))
                .andExpect(status().isOk());

        // Step 3: Increment
        mockMvc.perform(post("/internal/rooms/100/increment-times-booked"))
                .andExpect(status().isOk());

        verify(hotelService).confirmAvailability(eq(100L), any());
        verify(hotelService).finalizeBooking(100L, correlationId);
        verify(hotelService).incrementTimesBooked(100L);
    }
}
