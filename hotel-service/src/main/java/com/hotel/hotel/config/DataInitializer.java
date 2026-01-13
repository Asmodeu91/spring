package com.hotel.hotel.config;

import com.hotel.hotel.entity.Hotel;
import com.hotel.hotel.entity.Room;
import com.hotel.hotel.repository.HotelRepository;
import com.hotel.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Data initializer for demo and testing purposes.
 *
 * Preloads database with:
 * - Sample hotels
 * - Sample rooms with varying popularity (times_booked)
 * - Different room types and prices
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    @Override
    public void run(String... args) throws Exception {
        if (hotelRepository.count() == 0) {
            log.info("Initializing hotel data...");
            initializeHotels();
        } else {
            log.info("Database already contains hotels, skipping initialization");
        }
    }

    private void initializeHotels() {
        // Hotel 1: Luxury Downtown
        Hotel hotel1 = new Hotel();
        hotel1.setName("Luxury Downtown");
        hotel1.setAddress("123 Main Street, Downtown");
        hotelRepository.save(hotel1);
        log.info("Created hotel: {}", hotel1.getName());

        // Hotel 2: Beach Resort
        Hotel hotel2 = new Hotel();
        hotel2.setName("Beach Resort");
        hotel2.setAddress("456 Ocean Avenue, Beach");
        hotelRepository.save(hotel2);
        log.info("Created hotel: {}", hotel2.getName());

        // Hotel 3: Mountain Lodge
        Hotel hotel3 = new Hotel();
        hotel3.setName("Mountain Lodge");
        hotel3.setAddress("789 Peak Road, Mountains");
        hotelRepository.save(hotel3);
        log.info("Created hotel: {}", hotel3.getName());

        // Initialize rooms for Hotel 1
        initializeRoomsForHotel(hotel1, "Luxury Downtown");

        // Initialize rooms for Hotel 2
        initializeRoomsForHotel(hotel2, "Beach Resort");

        // Initialize rooms for Hotel 3
        initializeRoomsForHotel(hotel3, "Mountain Lodge");

        log.info("Hotel data initialization completed");
    }

    private void initializeRoomsForHotel(Hotel hotel, String hotelName) {
        List<Room> rooms = new ArrayList<>();

        // Single rooms
        for (int i = 1; i <= 10; i++) {
            Room room = new Room();
            room.setHotel(hotel);
            room.setNumber(String.format("10%d", i));
            room.setType("SINGLE");
            room.setPrice(80.0);
            room.setCapacity(1);
            room.setAvailable(true);
            room.setTimesBooked((long) (Math.random() * 20));
            room.setDescription("Cozy single room with modern amenities");
            rooms.add(room);
        }

        // Double rooms
        for (int i = 1; i <= 15; i++) {
            Room room = new Room();
            room.setHotel(hotel);
            room.setNumber(String.format("20%d", i));
            room.setType("DOUBLE");
            room.setPrice(120.0);
            room.setCapacity(2);
            room.setAvailable(true);
            room.setTimesBooked((long) (Math.random() * 50));  // More popular
            room.setDescription("Spacious double room with king bed");
            rooms.add(room);
        }

        // Suite rooms
        for (int i = 1; i <= 5; i++) {
            Room room = new Room();
            room.setHotel(hotel);
            room.setNumber(String.format("30%d", i));
            room.setType("SUITE");
            room.setPrice(200.0);
            room.setCapacity(4);
            room.setAvailable(true);
            room.setTimesBooked((long) (Math.random() * 30));  // Moderately popular
            room.setDescription("Luxurious suite with living area and premium amenities");
            rooms.add(room);
        }

        roomRepository.saveAll(rooms);
        log.info("Created {} rooms for hotel: {}", rooms.size(), hotelName);
    }
}