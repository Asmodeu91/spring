package com.hotel.booking.integration;

import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.RoomAvailabilityDTO;
import com.hotel.booking.service.HotelServiceClient;
import com.hotel.booking.service.impl.BookingServiceImpl;
import com.hotel.booking.entity.User;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.repository.UserRepository;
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
 * Integration tests for Booking Service and Hotel Service interaction.
 *
 * Tests the saga pattern:
 * - Confirm availability
 * - Finalize booking
 * - Release on failure
 * - Compensation for failed bookings
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Booking and Hotel Service Integration Tests")
class BookingAndHotelIntegrationTest {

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
    @DisplayName("Should complete full saga: confirm -> finalize -> increment")
    void testFullBookingSagaSuccess() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());

        // Step 1: Create PENDING booking
        com.hotel.booking.entity.Booking pendingBooking = new com.hotel.booking.entity.Booking();
        pendingBooking.setId(1L);
        pendingBooking.setStatus("PENDING");
        pendingBooking.setUser(testUser);
        pendingBooking.setRoomId(100L);
        pendingBooking.setStartDate(startDate);
        pendingBooking.setEndDate(endDate);
        pendingBooking.setCorrelationId(correlationId);

        // Step 2: CONFIRMED booking after saga
        com.hotel.booking.entity.Booking confirmedBooking = new com.hotel.booking.entity.Booking();
        confirmedBooking.setId(1L);
        confirmedBooking.setStatus("CONFIRMED");
        confirmedBooking.setUser(testUser);
        confirmedBooking.setRoomId(100L);
        confirmedBooking.setStartDate(startDate);
        confirmedBooking.setEndDate(endDate);
        confirmedBooking.setCorrelationId(correlationId);

        when(bookingRepository.save(any(com.hotel.booking.entity.Booking.class)))
                .thenReturn(pendingBooking)
                .thenReturn(confirmedBooking);

        // Step 3: Hotel service responses
        when(hotelServiceClient.confirmAvailability(eq(100L), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", correlationId));
        doNothing().when(hotelServiceClient).finalizeBooking(eq(100L), eq(correlationId));
        doNothing().when(hotelServiceClient).incrementTimesBooked(eq(100L));

        // When
        BookingResponseDTO result = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then - verify saga steps executed
        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        
        // Verify hotel service calls in order
        verify(hotelServiceClient).confirmAvailability(eq(100L), any());
        verify(hotelServiceClient).finalizeBooking(eq(100L), eq(correlationId));
        verify(hotelServiceClient).incrementTimesBooked(eq(100L));
        verify(hotelServiceClient, never()).releaseRoom(anyLong(), anyString());
    }

    @Test
    @DisplayName("Should compensate when finalize fails")
    void testSagaCompensationOnFinalizeFail() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());

        com.hotel.booking.entity.Booking pendingBooking = new com.hotel.booking.entity.Booking();
        pendingBooking.setId(1L);
        pendingBooking.setStatus("PENDING");
        pendingBooking.setUser(testUser);
        pendingBooking.setRoomId(100L);
        pendingBooking.setStartDate(startDate);
        pendingBooking.setEndDate(endDate);
        pendingBooking.setCorrelationId(correlationId);

        com.hotel.booking.entity.Booking cancelledBooking = new com.hotel.booking.entity.Booking();
        cancelledBooking.setId(1L);
        cancelledBooking.setStatus("CANCELLED");
        cancelledBooking.setUser(testUser);
        cancelledBooking.setRoomId(100L);
        cancelledBooking.setStartDate(startDate);
        cancelledBooking.setEndDate(endDate);
        cancelledBooking.setCorrelationId(correlationId);

        when(bookingRepository.save(any(com.hotel.booking.entity.Booking.class)))
                .thenReturn(pendingBooking)
                .thenReturn(cancelledBooking);

        // Confirm succeeds, but finalize fails
        when(hotelServiceClient.confirmAvailability(eq(100L), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", correlationId));
        doThrow(new RuntimeException("Finalize failed"))
                .when(hotelServiceClient).finalizeBooking(eq(100L), eq(correlationId));
        doNothing().when(hotelServiceClient).releaseRoom(eq(100L), eq(correlationId));

        // When
        BookingResponseDTO result = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then - booking should be CANCELLED and room should be released (compensation)
        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());
        
        // Verify compensation: release room
        verify(hotelServiceClient).confirmAvailability(eq(100L), any());
        verify(hotelServiceClient).finalizeBooking(eq(100L), eq(correlationId));
        verify(hotelServiceClient).releaseRoom(eq(100L), eq(correlationId));
        verify(hotelServiceClient, never()).incrementTimesBooked(anyLong());
    }

    @Test
    @DisplayName("Should handle hotel service unavailable gracefully")
    void testHotelServiceUnavailable() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());

        com.hotel.booking.entity.Booking pendingBooking = new com.hotel.booking.entity.Booking();
        pendingBooking.setId(1L);
        pendingBooking.setStatus("PENDING");
        pendingBooking.setUser(testUser);
        pendingBooking.setRoomId(100L);
        pendingBooking.setStartDate(startDate);
        pendingBooking.setEndDate(endDate);
        pendingBooking.setCorrelationId(correlationId);

        com.hotel.booking.entity.Booking cancelledBooking = new com.hotel.booking.entity.Booking();
        cancelledBooking.setId(1L);
        cancelledBooking.setStatus("CANCELLED");
        cancelledBooking.setUser(testUser);
        cancelledBooking.setRoomId(100L);
        cancelledBooking.setStartDate(startDate);
        cancelledBooking.setEndDate(endDate);
        cancelledBooking.setCorrelationId(correlationId);

        when(bookingRepository.save(any(com.hotel.booking.entity.Booking.class)))
                .thenReturn(pendingBooking)
                .thenReturn(cancelledBooking);

        // Hotel service is unavailable
        when(hotelServiceClient.confirmAvailability(eq(100L), any()))
                .thenThrow(new RuntimeException("Service unavailable"));

        // When
        BookingResponseDTO result = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then - booking should be CANCELLED due to unavailability
        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());
        
        // Verify retry was attempted
        verify(hotelServiceClient).confirmAvailability(eq(100L), any());
        verify(hotelServiceClient, never()).finalizeBooking(anyLong(), anyString());
    }

    @Test
    @DisplayName("Should maintain idempotency across saga steps")
    void testSagaIdempotency() {
        // Given - same request twice
        String correlationId = UUID.randomUUID().toString();
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        com.hotel.booking.entity.Booking existingBooking = new com.hotel.booking.entity.Booking();
        existingBooking.setId(1L);
        existingBooking.setStatus("CONFIRMED");
        existingBooking.setUser(testUser);
        existingBooking.setStartDate(startDate);
        existingBooking.setEndDate(endDate);
        existingBooking.setCorrelationId(correlationId);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(correlationId)).thenReturn(Optional.of(existingBooking));

        // When - execute twice
        BookingResponseDTO result1 = bookingService.createBooking(bookingRequest, "testuser", correlationId);
        BookingResponseDTO result2 = bookingService.createBooking(bookingRequest, "testuser", correlationId);

        // Then - same result, no duplicate saga execution
        assertEquals(result1.getId(), result2.getId());
        assertEquals(result1.getStatus(), result2.getStatus());
        
        // Verify hotel service was never called for duplicate request
        verify(hotelServiceClient, never()).confirmAvailability(anyLong(), any());
    }
}
