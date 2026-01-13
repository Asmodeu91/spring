package com.hotel.booking.service.impl;

import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.dto.RoomDTO;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.entity.User;
import com.hotel.booking.exception.BookingException;
import com.hotel.booking.exception.ResourceNotFoundException;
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
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookingServiceImpl.
 *
 * Tests cover:
 * - Booking creation with idempotency
 * - Booking retrieval and authorization
 * - Booking cancellation
 * - Statistics generation
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BookingServiceImpl Tests")
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HotelServiceClient hotelServiceClient;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private Booking testBooking;
    private BookingRequestDTO bookingRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");

        testBooking = new Booking();
        testBooking.setId(1L);
        testBooking.setUser(testUser);
        testBooking.setRoomId(100L);
        testBooking.setHotelId(1L);
        testBooking.setStartDate(LocalDate.now().plusDays(1));
        testBooking.setEndDate(LocalDate.now().plusDays(5));
        testBooking.setStatus("CONFIRMED");
        testBooking.setTotalPrice(500.0);
        testBooking.setCurrency("USD");

        bookingRequest = BookingRequestDTO.builder()
                .roomId(100L)
                .hotelId(1L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .guestCount(2)
                .totalPrice(500.0)
                .currency("USD")
                .autoSelect(false)
                .build();
    }

    @Test
    @DisplayName("Should create booking successfully with valid request")
    void testCreateBookingSuccess() {
        // Given
        String username = "testuser";
        String idempotencyKey = UUID.randomUUID().toString();

        Booking savedBooking = new Booking();
        savedBooking.setId(1L);
        savedBooking.setUser(testUser);
        savedBooking.setRoomId(100L);
        savedBooking.setStatus("CONFIRMED");
        savedBooking.setStartDate(LocalDate.now().plusDays(1));
        savedBooking.setEndDate(LocalDate.now().plusDays(5));

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);
        when(hotelServiceClient.confirmAvailability(anyLong(), any())).thenReturn(
                new RoomAvailabilityDTO(true, "Available", idempotencyKey)
        );
        doNothing().when(hotelServiceClient).finalizeBooking(anyLong(), anyString());
        doNothing().when(hotelServiceClient).incrementTimesBooked(anyLong());

        // When
        BookingResponseDTO response = bookingService.createBooking(bookingRequest, username, idempotencyKey);

        // Then
        assertNotNull(response);
        assertEquals(savedBooking.getId(), response.getId());
        assertEquals("CONFIRMED", response.getStatus());

        verify(userRepository).findByUsername(username);
        verify(hotelServiceClient).confirmAvailability(anyLong(), any());
        verify(hotelServiceClient).finalizeBooking(anyLong(), anyString());
    }

    @Test
    @DisplayName("Should return idempotent response for duplicate request")
    void testCreateBookingIdempotency() {
        // Given
        String username = "testuser";
        String idempotencyKey = UUID.randomUUID().toString();

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(idempotencyKey)).thenReturn(Optional.of(testBooking));

        // When
        BookingResponseDTO response = bookingService.createBooking(bookingRequest, username, idempotencyKey);

        // Then
        assertNotNull(response);
        assertEquals(testBooking.getId(), response.getId());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should throw exception for past start date")
    void testCreateBookingWithPastDate() {
        // Given
        String username = "testuser";
        bookingRequest.setStartDate(LocalDate.now().minusDays(1));

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(BookingException.class, () ->
                bookingService.createBooking(bookingRequest, username, UUID.randomUUID().toString())
        );
    }

    @Test
    @DisplayName("Should throw exception for invalid date range")
    void testCreateBookingWithInvalidDateRange() {
        // Given
        String username = "testuser";
        bookingRequest.setStartDate(LocalDate.now().plusDays(5));
        bookingRequest.setEndDate(LocalDate.now().plusDays(1));

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(BookingException.class, () ->
                bookingService.createBooking(bookingRequest, username, UUID.randomUUID().toString())
        );
    }

    @Test
    @DisplayName("Should retrieve booking with proper authorization")
    void testGetBookingSuccess() {
        // Given
        String username = "testuser";
        Long bookingId = 1L;

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(testBooking));

        // When
        BookingResponseDTO response = bookingService.getBooking(bookingId, username);

        // Then
        assertNotNull(response);
        assertEquals(bookingId, response.getId());
    }

    @Test
    @DisplayName("Should throw exception when accessing other user's booking")
    void testGetBookingAccessDenied() {
        // Given
        String username = "otheruser";
        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setUsername(username);
        otherUser.setRole("USER");

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(otherUser));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));

        // When & Then
        assertThrows(IllegalAccessError.class, () ->
                bookingService.getBooking(1L, username)
        );
    }

    @Test
    @DisplayName("Should throw exception when booking not found")
    void testGetBookingNotFound() {
        // Given
        String username = "testuser";

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () ->
                bookingService.getBooking(999L, username)
        );
    }

    @Test
    @DisplayName("Should cancel booking successfully")
    void testCancelBookingSuccess() {
        // Given
        String username = "testuser";
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);
        
        testBooking.setStatus("CONFIRMED");
        testBooking.setCorrelationId(correlationId);
        testBooking.setRoomId(100L);
        testBooking.setStartDate(startDate);
        testBooking.setEndDate(endDate);

        Booking cancelledBooking = new Booking();
        cancelledBooking.setId(1L);
        cancelledBooking.setUser(testUser);
        cancelledBooking.setRoomId(100L);
        cancelledBooking.setStatus("CANCELLED");
        cancelledBooking.setCorrelationId(correlationId);
        cancelledBooking.setStartDate(startDate);
        cancelledBooking.setEndDate(endDate);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(cancelledBooking);
        doNothing().when(hotelServiceClient).releaseRoom(anyLong(), anyString());

        // When
        BookingResponseDTO response = bookingService.cancelBooking(1L, username, "Changed plans");

        // Then
        assertNotNull(response);
        assertEquals("CANCELLED", response.getStatus());
        verify(hotelServiceClient).releaseRoom(eq(100L), eq(correlationId));
    }

    @Test
    @DisplayName("Should retrieve user booking statistics")
    void testGetUserBookingStatistics() {
        // Given
        String username = "testuser";
        testBooking.setStatus("CONFIRMED");
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByUserId(testUser.getId()))
                .thenReturn(Collections.singletonList(testBooking));

        // When
        var stats = bookingService.getUserBookingStatistics(username);

        // Then
        assertNotNull(stats);
        assertEquals(1L, stats.getTotalBookings());
        assertEquals(1L, stats.getConfirmedBookings());
    }
}
