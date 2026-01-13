package com.hotel.booking.service.impl;

import com.hotel.booking.dto.AvailabilityRequestDTO;
import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.entity.User;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.repository.UserRepository;
import com.hotel.booking.service.HotelServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Saga pattern tests for BookingService.
 *
 * Tests cover:
 * - Two-step confirmation: PENDING -> CONFIRMED
 * - Compensation (release) on failure
 * - Idempotency under concurrent load
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BookingService Saga Pattern Tests")
class BookingServiceSagaTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HotelServiceClient hotelServiceClient;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private BookingRequestDTO bookingRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole("USER");

        bookingRequest = BookingRequestDTO.builder()
                .roomId(100L)
                .hotelId(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .guestCount(2)
                .totalPrice(500.0)
                .autoSelect(false)
                .build();
    }

    @Test
    @DisplayName("Should execute two-step confirmation: PENDING -> CONFIRMED")
    void testTwoStepConfirmationSuccess() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        Booking pendingBooking = new Booking();
        pendingBooking.setId(1L);
        pendingBooking.setStatus("PENDING");
        pendingBooking.setUser(testUser);
        pendingBooking.setRoomId(100L);
        pendingBooking.setStartDate(startDate);
        pendingBooking.setEndDate(endDate);
        pendingBooking.setCorrelationId(correlationId);

        Booking confirmedBooking = new Booking();
        confirmedBooking.setId(1L);
        confirmedBooking.setStatus("CONFIRMED");
        confirmedBooking.setUser(testUser);
        confirmedBooking.setRoomId(100L);
        confirmedBooking.setStartDate(startDate);
        confirmedBooking.setEndDate(endDate);
        confirmedBooking.setCorrelationId(correlationId);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class)))
                .thenReturn(pendingBooking)
                .thenReturn(confirmedBooking);
        when(hotelServiceClient.confirmAvailability(anyLong(), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", correlationId));
        doNothing().when(hotelServiceClient).finalizeBooking(anyLong(), anyString());
        doNothing().when(hotelServiceClient).incrementTimesBooked(anyLong());

        // When
        BookingResponseDTO result = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then
        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        verify(hotelServiceClient).confirmAvailability(eq(100L), any(AvailabilityRequestDTO.class));
        verify(hotelServiceClient).finalizeBooking(eq(100L), eq(correlationId));
        verify(hotelServiceClient).incrementTimesBooked(eq(100L));
    }

    @Test
    @DisplayName("Should compensate (release room) when finalization fails")
    void testCompensationOnFinalizationFailure() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        Booking pendingBooking = new Booking();
        pendingBooking.setId(1L);
        pendingBooking.setStatus("PENDING");
        pendingBooking.setUser(testUser);
        pendingBooking.setRoomId(100L);
        pendingBooking.setStartDate(startDate);
        pendingBooking.setEndDate(endDate);
        pendingBooking.setCorrelationId(correlationId);

        Booking cancelledBooking = new Booking();
        cancelledBooking.setId(1L);
        cancelledBooking.setStatus("CANCELLED");
        cancelledBooking.setUser(testUser);
        cancelledBooking.setRoomId(100L);
        cancelledBooking.setStartDate(startDate);
        cancelledBooking.setEndDate(endDate);
        cancelledBooking.setCorrelationId(correlationId);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class)))
                .thenReturn(pendingBooking)
                .thenReturn(cancelledBooking);
        when(hotelServiceClient.confirmAvailability(anyLong(), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", correlationId));
        doThrow(new RuntimeException("Finalization failed"))
                .when(hotelServiceClient).finalizeBooking(anyLong(), anyString());
        doNothing().when(hotelServiceClient).releaseRoom(anyLong(), anyString());

        // When
        BookingResponseDTO result = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then
        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());
        verify(hotelServiceClient).confirmAvailability(eq(100L), any(AvailabilityRequestDTO.class));
        verify(hotelServiceClient).finalizeBooking(eq(100L), eq(correlationId));
        verify(hotelServiceClient).releaseRoom(eq(100L), eq(correlationId));
        verify(hotelServiceClient, never()).incrementTimesBooked(anyLong());
    }

    @Test
    @DisplayName("Should try next room candidate if confirmation fails")
    void testFallbackToNextCandidateOnFailure() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        bookingRequest.setAutoSelect(true);
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        Booking pendingBooking = new Booking();
        pendingBooking.setId(1L);
        pendingBooking.setStatus("PENDING");
        pendingBooking.setUser(testUser);
        pendingBooking.setStartDate(startDate);
        pendingBooking.setEndDate(endDate);
        pendingBooking.setCorrelationId(correlationId);

        Booking confirmedBooking = new Booking();
        confirmedBooking.setId(1L);
        confirmedBooking.setStatus("CONFIRMED");
        confirmedBooking.setUser(testUser);
        confirmedBooking.setRoomId(101L);
        confirmedBooking.setStartDate(startDate);
        confirmedBooking.setEndDate(endDate);
        confirmedBooking.setCorrelationId(correlationId);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class)))
                .thenReturn(pendingBooking)
                .thenReturn(confirmedBooking);

        // First room fails
        when(hotelServiceClient.confirmAvailability(eq(100L), any())).thenReturn(
                new RoomAvailabilityDTO(false, "Not available", correlationId)
        );

        // Second room succeeds
        when(hotelServiceClient.confirmAvailability(eq(101L), any())).thenReturn(
                new RoomAvailabilityDTO(true, "Available", correlationId)
        );

        doNothing().when(hotelServiceClient).finalizeBooking(eq(101L), eq(correlationId));
        doNothing().when(hotelServiceClient).incrementTimesBooked(eq(101L));

        // When
        BookingResponseDTO result = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then
        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals(101L, result.getRoomId());
        verify(hotelServiceClient).confirmAvailability(eq(101L), any(AvailabilityRequestDTO.class));
    }

    @Test
    @DisplayName("Should handle idempotent duplicate requests")
    void testIdempotentDuplicateRequest() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        Booking existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setStatus("CONFIRMED");
        existingBooking.setUser(testUser);
        existingBooking.setStartDate(startDate);
        existingBooking.setEndDate(endDate);
        existingBooking.setCorrelationId(correlationId);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.of(existingBooking));

        // When
        BookingResponseDTO firstCall = bookingService.createBooking(bookingRequest, "testuser", correlationId);
        BookingResponseDTO secondCall = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then
        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertEquals(firstCall.getId(), secondCall.getId());
        assertEquals(firstCall.getStatus(), secondCall.getStatus());
        verify(bookingRepository, times(2)).findByCorrelationId(correlationId);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should cancel booking and release room on user request")
    void testCancelBookingAndReleaseRoom() {
        // Given
        String username = "testuser";
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        String correlationId = UUID.randomUUID().toString();

        Booking confirmedBooking = new Booking();
        confirmedBooking.setId(1L);
        confirmedBooking.setStatus("CONFIRMED");
        confirmedBooking.setUser(testUser);
        confirmedBooking.setRoomId(100L);
        confirmedBooking.setStartDate(startDate);
        confirmedBooking.setEndDate(endDate);
        confirmedBooking.setCorrelationId(correlationId);

        Booking cancelledBooking = new Booking();
        cancelledBooking.setId(1L);
        cancelledBooking.setStatus("CANCELLED");
        cancelledBooking.setUser(testUser);
        cancelledBooking.setRoomId(100L);
        cancelledBooking.setStartDate(startDate);
        cancelledBooking.setEndDate(endDate);
        cancelledBooking.setCorrelationId(correlationId);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(confirmedBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(cancelledBooking);
        doNothing().when(hotelServiceClient).releaseRoom(eq(100L), eq(correlationId));

        // When
        BookingResponseDTO result = bookingService.cancelBooking(1L, username, "User requested");

        // Then
        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());
        verify(hotelServiceClient).releaseRoom(eq(100L), eq(correlationId));
    }
}
