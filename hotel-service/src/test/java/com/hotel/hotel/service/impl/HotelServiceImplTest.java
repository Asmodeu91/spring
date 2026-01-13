package com.hotel.hotel.service.impl;

import com.hotel.hotel.dto.AvailabilityRequestDTO;
import com.hotel.hotel.dto.HotelDTO;
import com.hotel.hotel.dto.RoomAvailabilityDTO;
import com.hotel.hotel.dto.RoomDTO;
import com.hotel.hotel.entity.BookingRecord;
import com.hotel.hotel.entity.Hotel;
import com.hotel.hotel.entity.Room;
import com.hotel.hotel.exception.ResourceNotFoundException;
import com.hotel.hotel.exception.RoomNotAvailableException;
import com.hotel.hotel.mapper.HotelMapper;
import com.hotel.hotel.mapper.RoomMapper;
import com.hotel.hotel.repository.BookingRecordRepository;
import com.hotel.hotel.repository.HotelRepository;
import com.hotel.hotel.repository.RoomRepository;
import com.hotel.hotel.validation.HotelValidator;
import com.hotel.hotel.validation.RoomValidator;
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
 * Unit tests for HotelServiceImpl.
 *
 * Tests cover:
 * - Hotel CRUD operations
 * - Room availability checking
 * - Booking confirmation and release
 * - Room popularity tracking (times_booked)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HotelServiceImpl Tests")
class HotelServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private BookingRecordRepository bookingRecordRepository;

    @Mock
    private HotelMapper hotelMapper;

    @Mock
    private RoomMapper roomMapper;

    @Mock
    private HotelValidator hotelValidator;

    @Mock
    private RoomValidator roomValidator;

    @InjectMocks
    private HotelServiceImpl hotelService;

    private Hotel testHotel;
    private Room testRoom;
    private HotelDTO hotelDTO;
    private RoomDTO roomDTO;

    @BeforeEach
    void setUp() {
        testHotel = new Hotel();
        testHotel.setId(1L);
        testHotel.setName("Test Hotel");
        testHotel.setAddress("123 Main St");

        hotelDTO = HotelDTO.builder()
                .id(1L)
                .name("Test Hotel")
                .address("123 Main St")
                .build();

        testRoom = new Room();
        testRoom.setId(100L);
        testRoom.setNumber("101");
        testRoom.setType("DOUBLE");
        testRoom.setPrice(100.0);
        testRoom.setCapacity(2);
        testRoom.setAvailable(true);
        testRoom.setTimesBooked(0L);
        testRoom.setHotel(testHotel);

        roomDTO = RoomDTO.builder()
                .id(100L)
                .number("101")
                .type("DOUBLE")
                .price(100.0)
                .capacity(2)
                .hotelId(1L)
                .build();
    }

    @Test
    @DisplayName("Should create hotel successfully")
    void testCreateHotelSuccess() {
        // Given
        when(hotelMapper.toEntity(hotelDTO)).thenReturn(testHotel);
        when(hotelRepository.save(testHotel)).thenReturn(testHotel);
        when(hotelMapper.toDTO(testHotel)).thenReturn(hotelDTO);

        // When
        HotelDTO result = hotelService.createHotel(hotelDTO);

        // Then
        assertNotNull(result);
        assertEquals(hotelDTO.getId(), result.getId());
        verify(hotelValidator).validateHotel(hotelDTO);
        verify(hotelRepository).save(testHotel);
    }

    @Test
    @DisplayName("Should create room successfully")
    void testCreateRoomSuccess() {
        // Given
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        when(roomRepository.existsByNumberAndHotelId("101", 1L)).thenReturn(false);
        when(roomMapper.toEntity(roomDTO)).thenReturn(testRoom);
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
        when(roomMapper.toDTO(testRoom)).thenReturn(roomDTO);

        // When
        RoomDTO result = hotelService.createRoom(roomDTO);

        // Then
        assertNotNull(result);
        assertEquals(roomDTO.getId(), result.getId());
        verify(roomValidator).validateRoom(roomDTO);
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    @DisplayName("Should throw exception when creating room with duplicate number")
    void testCreateRoomDuplicateNumber() {
        // Given
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(testHotel));
        when(roomRepository.existsByNumberAndHotelId("101", 1L)).thenReturn(true);

        // When & Then
        assertThrows(RoomNotAvailableException.class, () ->
                hotelService.createRoom(roomDTO)
        );
    }

    @Test
    @DisplayName("Should confirm room availability successfully")
    void testConfirmAvailabilitySuccess() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        AvailabilityRequestDTO request = new AvailabilityRequestDTO();
        request.setCorrelationId(correlationId);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));
        request.setGuestCount(2);
        request.setBookingId(1L);

        when(bookingRecordRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());
        when(roomRepository.findById(100L)).thenReturn(Optional.of(testRoom));
        when(bookingRecordRepository.findByRoomIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                100L, request.getEndDate(), request.getStartDate()))
                .thenReturn(Collections.emptyList());
        when(bookingRecordRepository.save(any(BookingRecord.class))).thenReturn(new BookingRecord());

        // When
        RoomAvailabilityDTO result = hotelService.confirmAvailability(100L, request);

        // Then
        assertNotNull(result);
        assertTrue(result.getIsAvailable());
        verify(bookingRecordRepository).save(any(BookingRecord.class));
    }

    @Test
    @DisplayName("Should throw exception when confirming availability for booked room")
    void testConfirmAvailabilityRoomBooked() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        AvailabilityRequestDTO request = new AvailabilityRequestDTO();
        request.setCorrelationId(correlationId);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));
        request.setGuestCount(2);

        BookingRecord existingBooking = new BookingRecord();
        existingBooking.setStatus("CONFIRMED");

        when(bookingRecordRepository.findByCorrelationId(correlationId)).thenReturn(Optional.empty());
        when(roomRepository.findById(100L)).thenReturn(Optional.of(testRoom));
        when(bookingRecordRepository.findByRoomIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                100L, request.getEndDate(), request.getStartDate()))
                .thenReturn(Collections.singletonList(existingBooking));

        // When & Then
        assertThrows(RoomNotAvailableException.class, () ->
                hotelService.confirmAvailability(100L, request)
        );
    }

    @Test
    @DisplayName("Should release room successfully")
    void testReleaseRoomSuccess() {
        // Given
        String correlationId = UUID.randomUUID().toString();
        BookingRecord bookingRecord = new BookingRecord();
        bookingRecord.setStatus("PENDING");

        when(bookingRecordRepository.findByCorrelationId(correlationId))
                .thenReturn(Optional.of(bookingRecord));

        // When
        hotelService.releaseRoom(100L, correlationId);

        // Then
        verify(bookingRecordRepository).delete(bookingRecord);
    }

    @Test
    @DisplayName("Should increment times_booked for room")
    void testIncrementTimesBooked() {
        // Given
        when(roomRepository.findById(100L)).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);

        long initialCount = testRoom.getTimesBooked();

        // When
        hotelService.incrementTimesBooked(100L);

        // Then
        verify(roomRepository).save(testRoom);
        assertEquals(initialCount + 1, testRoom.getTimesBooked());
    }

    @Test
    @DisplayName("Should retrieve available rooms by date range")
    void testGetAvailableRooms() {
        // Given
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(5);

        when(roomRepository.findAvailableRooms(1L, startDate, endDate))
                .thenReturn(Collections.singletonList(testRoom));
        when(roomMapper.toDTO(testRoom)).thenReturn(roomDTO);

        // When
        var result = hotelService.getAvailableRooms(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(roomDTO.getId(), result.get(0).getId());
    }

    @Test
    @DisplayName("Should retrieve recommended rooms sorted by times_booked")
    void testGetRecommendedRooms() {
        // Given
        Room lessBookedRoom = new Room();
        lessBookedRoom.setId(101L);
        lessBookedRoom.setTimesBooked(0L);
        lessBookedRoom.setAvailable(true);

        Room moreBookedRoom = new Room();
        moreBookedRoom.setId(102L);
        moreBookedRoom.setTimesBooked(5L);
        moreBookedRoom.setAvailable(true);

        when(roomRepository.findByAvailableTrue()).thenReturn(
                java.util.Arrays.asList(moreBookedRoom, lessBookedRoom)
        );

        RoomDTO lessBookedDTO = RoomDTO.builder().id(101L).build();
        RoomDTO moreBookedDTO = RoomDTO.builder().id(102L).build();

        when(roomMapper.toDTO(lessBookedRoom)).thenReturn(lessBookedDTO);
        when(roomMapper.toDTO(moreBookedRoom)).thenReturn(moreBookedDTO);

        // When
        var result = hotelService.getRecommendedRooms();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(101L, result.get(0).getId());  // Least booked first
    }
}