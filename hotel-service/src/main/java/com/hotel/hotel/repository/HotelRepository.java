package com.hotel.hotel.repository;

import com.hotel.hotel.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Hotel entity.
 *
 * Provides database operations for hotels including standard CRUD operations
 * and custom queries for hotel search and filtering.
 */
@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    /**
     * Finds a hotel by its name.
     *
     * Args:
     *     name: Hotel name to search for
     *
     * Returns:
     *     Optional containing the hotel if found
     */
    Optional<Hotel> findByName(String name);

    /**
     * Finds all active hotels.
     *
     * Returns:
     *     List of active hotels
     */
    List<Hotel> findByIsActiveTrue();

    /**
     * Finds hotels by city.
     *
     * Args:
     *     city: City name
     *
     * Returns:
     *     List of hotels in the specified city
     */
    List<Hotel> findByCity(String city);

    /**
     * Finds hotels by country.
     *
     * Args:
     *     country: Country name
     *
     * Returns:
     *     List of hotels in the specified country
     */
    List<Hotel> findByCountry(String country);

    /**
     * Searches hotels by name, city, or country.
     *
     * Args:
     *     searchTerm: Search term to match against name, city, or country
     *
     * Returns:
     *     List of matching hotels
     */
    @Query("SELECT h FROM Hotel h WHERE " +
            "LOWER(h.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(h.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(h.country) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Hotel> searchHotels(@Param("searchTerm") String searchTerm);

    /**
     * Counts total number of active hotels.
     *
     * Returns:
     *     Count of active hotels
     */
    long countByIsActiveTrue();
}
