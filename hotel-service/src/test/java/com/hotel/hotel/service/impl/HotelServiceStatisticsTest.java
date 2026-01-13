package com.hotel.hotel.service.impl;

import com.hotel.hotel.dto.HotelStatisticsDTO;
import com.hotel.hotel.entity.Hotel;
import com.hotel.hotel.entity.Room;
import com.hotel.hotel.repository.BookingRecordRepository;
import com.hotel.hotel.repository.HotelRepository;
import com.hotel.hotel.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Tests for Hotel Service statistics and analytics.
 *
 * Tests cover:
 * - Room popularity statistics
 * - Occupancy rates
 * - Booking period analysis
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HotelService Statistics Tests")
class HotelServiceStatisticsTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private BookingRecordRepository bookingRecordRepository;

    @InjectMocks
    private HotelServiceImpl hotelService;

    private Hotel testHotel;
    private List<Room> testRooms;

    @BeforeEach
    void setUp() {
        testHotel = new Hotel();
        testHotel.setId(1L);
        testHotel.setName("Test Hotel");
        testHotel.setAddress("123 Test St");

        testRooms = new ArrayList<>();

        // Create rooms with different booking frequencies
        Room room1 = new Room();
        room1.setId(100L);
        room1.setNumber("101");
        room1.setHotel(testHotel);
        room1.setTimesBooked(10L);
        room1.setAvailable(true);
        testRooms.add(room1);

        Room room2 = new Room();
        room2.setId(101L);
        room2.setNumber("102");
        room2.setHotel(testHotel);
        room2.setTimesBooked(5L);
        room2.setAvailable(false);
        testRooms.add(room2);

        Room room3 = new Room();
        room3.setId(102L);
        room3.setNumber("103");
        room3.setHotel(testHotel);
        room3.setTimesBooked(15L);
        room3.setAvailable(true);
        testRooms.add(room3);
    }

    @Test
    @DisplayName("Should calculate hotel statistics correctly")
    void testGetHotelStatistics() {
        // Given
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        when(roomRepository.findByHotelId(1L)).thenReturn(testRooms);
        when(roomRepository.countByHotelId(1L)).thenReturn(3L);
        when(roomRepository.countByHotelIdAndAvailableTrue(1L)).thenReturn(2L);
        when(bookingRecordRepository.countByRoomHotelIdAndCreatedAtBetween(
                anyLong(), any(), any())).thenReturn(5L);

        // When
        HotelStatisticsDTO stats = hotelService.getStatistics(
                1L, LocalDate.now().minusDays(30), LocalDate.now());

        // Then
        assertNotNull(stats);
        assertEquals(1L, stats.getHotelId());
        assertEquals("Test Hotel", stats.getHotelName());
        assertEquals(3L, stats.getTotalRooms());
        assertEquals(2L, stats.getAvailableRooms());
        
        // Occupancy rate: (3-2)/3 = 33.33%
        assertEquals(33.33, stats.getOccupancyRate(), 0.01);
        
        // Most popular room
        assertEquals(102L, stats.getMostPopularRoomId());
        assertEquals("103", stats.getMostPopularRoomNumber());
        assertEquals(15L, stats.getMostPopularRoomBookings());
        
        // Least popular room
        assertEquals(101L, stats.getLeastPopularRoomId());
        assertEquals("102", stats.getLeastPopularRoomNumber());
        assertEquals(5L, stats.getLeastPopularRoomBookings());
    }

    @Test
    @DisplayName("Should identify room distribution issues (high variance)")
    void testRoomDistributionAnalysis() {
        // Given - rooms with very different booking counts
        Room room1 = new Room();
        room1.setId(100L);
        room1.setNumber("101");
        room1.setTimesBooked(50L);

        Room room2 = new Room();
        room2.setId(101L);
        room2.setNumber("102");
        room2.setTimesBooked(2L);

        List<Room> rooms = List.of(room1, room2);

        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        when(roomRepository.findByHotelId(1L)).thenReturn(rooms);
        when(roomRepository.countByHotelId(1L)).thenReturn(2L);
        when(roomRepository.countByHotelIdAndAvailableTrue(1L)).thenReturn(2L);

        // When
        HotelStatisticsDTO stats = hotelService.getStatistics(1L, null, null);

        // Then
        assertNotNull(stats);
        assertEquals(50L, stats.getMostPopularRoomBookings());
        assertEquals(2L, stats.getLeastPopularRoomBookings());
        
        // Variance is high (50 vs 2) - indicates uneven distribution
        long variance = stats.getMostPopularRoomBookings() - stats.getLeastPopularRoomBookings();
        assertTrue(variance > 30, "Room distribution is not balanced");
    }

    @Test
    @DisplayName("Should get system-wide statistics")
    void testSystemWideStatistics() {
        // Given
        when(hotelRepository.count()).thenReturn(5L);
        when(roomRepository.count()).thenReturn(50L);
        when(roomRepository.countByAvailableTrue()).thenReturn(30L);
        
        List<Room> topRooms = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Room room = new Room();
            room.setId((long) (100 + i));
            room.setNumber("Room " + (100 + i));
            room.setTimesBooked((long) (20 - i * 2));
            topRooms.add(room);
        }
        when(roomRepository.findTop5ByOrderByTimesBookedDesc()).thenReturn(topRooms);

        // When
        HotelStatisticsDTO stats = hotelService.getStatistics(null, null, null);

        // Then
        assertNotNull(stats);
        assertEquals(5L, stats.getTotalHotels());
        assertEquals(50L, stats.getTotalRooms());
        assertEquals(30L, stats.getAvailableRooms());
        assertEquals(5, stats.getMostPopularRooms().size());
        assertTrue(stats.getMostPopularRooms().get(0).contains("100"));
    }
}
