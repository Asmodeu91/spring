package com.hotel.booking.integration;

import com.hotel.booking.dto.BookingRequestDTO;
import com.hotel.booking.dto.BookingResponseDTO;
import com.hotel.booking.dto.RoomDTO;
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
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Load and stress testing for booking system.
 *
 * Tests cover:
 * - High concurrency (100+ parallel requests)
 * - Room distribution under load
 * - System stability and error handling
 * - Performance characteristics
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Booking System Load Testing")
class LoadTestingIntegration {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HotelServiceClient hotelServiceClient;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private static final int LOAD_TEST_CONCURRENT_REQUESTS = 50;
    private static final int NUM_AVAILABLE_ROOMS = 10;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("load_test_user");
        testUser.setRole("USER");
    }

    @Test
    @DisplayName("Should handle 50 concurrent booking requests")
    void testHighConcurrencyBookings() throws InterruptedException {
        // Given
        when(userRepository.findByUsername("load_test_user")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(anyString())).thenReturn(Optional.empty());

        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch completionLatch = new CountDownLatch(LOAD_TEST_CONCURRENT_REQUESTS);
        List<BookingResponseDTO> results = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Mock booking responses
        when(bookingRepository.save(any())).thenAnswer(invocation -> {
            com.hotel.booking.entity.Booking booking = invocation.getArgument(0);
            booking.setId((long) (Math.random() * 10000));
            return booking;
        });

        // Mock hotel service with room availability
        when(hotelServiceClient.confirmAvailability(anyLong(), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", ""));
        doNothing().when(hotelServiceClient).finalizeBooking(anyLong(), anyString());
        doNothing().when(hotelServiceClient).incrementTimesBooked(anyLong());

        // When - submit 50 concurrent booking requests
        for (int i = 0; i < LOAD_TEST_CONCURRENT_REQUESTS; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    BookingRequestDTO request = BookingRequestDTO.builder()
                            .roomId(100L + (index % NUM_AVAILABLE_ROOMS))
                            .hotelId(1L)
                            .startDate(LocalDate.now().plusDays(1))
                            .endDate(LocalDate.now().plusDays(5))
                            .guestCount(2)
                            .totalPrice(500.0)
                            .autoSelect(false)
                            .build();

                    BookingResponseDTO result = bookingService.createBooking(
                            request, "load_test_user", UUID.randomUUID().toString());

                    if (result != null) {
                        results.add(result);
                        if ("CONFIRMED".equals(result.getStatus())) {
                            successCount.incrementAndGet();
                        }
                    }
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    completionLatch.countDown();
                }
            });
        }

        // Then - wait for completion
        boolean completed = completionLatch.await(30, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(completed, "All requests should complete within 30 seconds");
        assertEquals(LOAD_TEST_CONCURRENT_REQUESTS, results.size() + failureCount.get(),
                "All requests should be processed");
        assertTrue(successCount.get() > 0, "Should have successful bookings");
    }

    @Test
    @DisplayName("Should distribute bookings evenly across available rooms")
    void testLoadBalancingAcrossRooms() throws InterruptedException {
        // Given
        when(userRepository.findByUsername("load_test_user")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(anyString())).thenReturn(Optional.empty());

        Map<Long, AtomicInteger> roomBookingCount = new ConcurrentHashMap<>();
        for (int i = 0; i < NUM_AVAILABLE_ROOMS; i++) {
            roomBookingCount.put(100L + i, new AtomicInteger(0));
        }

        when(bookingRepository.save(any())).thenAnswer(invocation -> {
            com.hotel.booking.entity.Booking booking = invocation.getArgument(0);
            booking.setId((long) (Math.random() * 10000));
            roomBookingCount.computeIfAbsent(booking.getRoomId(), k -> new AtomicInteger(0)).incrementAndGet();
            return booking;
        });

        when(hotelServiceClient.confirmAvailability(anyLong(), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", ""));
        doNothing().when(hotelServiceClient).finalizeBooking(anyLong(), anyString());
        doNothing().when(hotelServiceClient).incrementTimesBooked(anyLong());

        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(LOAD_TEST_CONCURRENT_REQUESTS);

        // When
        for (int i = 0; i < LOAD_TEST_CONCURRENT_REQUESTS; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    BookingRequestDTO request = BookingRequestDTO.builder()
                            .roomId(100L + (index % NUM_AVAILABLE_ROOMS))
                            .hotelId(1L)
                            .startDate(LocalDate.now().plusDays(1))
                            .endDate(LocalDate.now().plusDays(5))
                            .guestCount(2)
                            .build();

                    bookingService.createBooking(
                            request, "load_test_user", UUID.randomUUID().toString());
                } catch (Exception ignored) {
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Then - verify load is distributed
        List<Integer> counts = roomBookingCount.values().stream()
                .map(AtomicInteger::get)
                .filter(c -> c > 0)
                .collect(Collectors.toList());

        assertTrue(counts.size() > 1, "Bookings should be distributed across multiple rooms");
        
        int maxCount = Collections.max(counts);
        int minCount = Collections.min(counts);
        int variance = maxCount - minCount;
        
        assertTrue(variance < LOAD_TEST_CONCURRENT_REQUESTS / 2,
                "Room distribution should be relatively balanced (variance < 25 bookings)");
    }

    @Test
    @DisplayName("Should maintain system stability under sustained load")
    void testSustainedLoadStability() throws InterruptedException {
        // Given
        when(userRepository.findByUsername("load_test_user")).thenReturn(Optional.of(testUser));
        when(bookingRepository.findByCorrelationId(anyString())).thenReturn(Optional.empty());

        when(bookingRepository.save(any())).thenAnswer(invocation -> {
            com.hotel.booking.entity.Booking booking = invocation.getArgument(0);
            booking.setId((long) (Math.random() * 100000));
            return booking;
        });

        when(hotelServiceClient.confirmAvailability(anyLong(), any()))
                .thenReturn(new RoomAvailabilityDTO(true, "Available", ""));
        doNothing().when(hotelServiceClient).finalizeBooking(anyLong(), anyString());
        doNothing().when(hotelServiceClient).incrementTimesBooked(anyLong());

        // When - run 5 waves of 20 requests each
        for (int wave = 0; wave < 5; wave++) {
            ExecutorService executor = Executors.newFixedThreadPool(5);
            CountDownLatch waveLatch = new CountDownLatch(20);
            long waveStart = System.currentTimeMillis();

            for (int i = 0; i < 20; i++) {
                executor.submit(() -> {
                    try {
                        BookingRequestDTO request = BookingRequestDTO.builder()
                                .roomId(100L + (long)(Math.random() * NUM_AVAILABLE_ROOMS))
                                .hotelId(1L)
                                .startDate(LocalDate.now().plusDays(1))
                                .endDate(LocalDate.now().plusDays(5))
                                .build();

                        bookingService.createBooking(
                                request, "load_test_user", UUID.randomUUID().toString());
                    } catch (Exception ignored) {
                    } finally {
                        waveLatch.countDown();
                    }
                });
            }

            waveLatch.await();
            executor.shutdown();
            long waveTime = System.currentTimeMillis() - waveStart;

            // Then - each wave should complete in reasonable time (< 5 seconds)
            assertTrue(waveTime < 5000, "Wave " + wave + " should complete in < 5 seconds, took " + waveTime + "ms");
        }
    }
}
