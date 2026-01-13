package com.hotel.hotel.controller.internal;

import com.hotel.hotel.dto.AvailabilityRequestDTO;
import com.hotel.hotel.dto.RoomAvailabilityDTO;
import com.hotel.hotel.service.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/internal/rooms")
@RequiredArgsConstructor
public class RoomInternalController {

    private final HotelService hotelService;

    @PostMapping("/{id}/confirm-availability")
    public ResponseEntity<RoomAvailabilityDTO> confirmAvailability(
            @PathVariable Long id,
            @RequestBody AvailabilityRequestDTO request) {

        log.info("Internal request to confirm availability for room {} with correlationId: {}",
                id, request.getCorrelationId());

        try {
            RoomAvailabilityDTO response = hotelService.confirmAvailability(id, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error confirming availability for room {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new RoomAvailabilityDTO(false, e.getMessage(), request.getCorrelationId()));
        }
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<Void> releaseRoom(
            @PathVariable Long id,
            @RequestParam String correlationId) {

        log.info("Internal request to release room {} with correlationId: {}", id, correlationId);

        try {
            hotelService.releaseRoom(id, correlationId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error releasing room {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Finalize booking (two-step saga: confirm -> finalize).
     *
     * @param id room ID
     * @param correlationId booking correlation ID
     * @return ResponseEntity with status
     */
    @PostMapping("/{id}/finalize")
    public ResponseEntity<Void> finalizeBooking(
            @PathVariable Long id,
            @RequestParam String correlationId) {

        log.info("Internal request to finalize booking for room {} with correlationId: {}",
                id, correlationId);

        try {
            hotelService.finalizeBooking(id, correlationId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error finalizing booking for room {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    /**
     * Increment room popularity counter.
     *
     * @param id room ID
     * @return ResponseEntity with status
     */
    @PostMapping("/{id}/increment-times-booked")
    public ResponseEntity<Void> incrementTimesBooked(@PathVariable Long id) {
        log.info("Incrementing times_booked for room {}", id);

        try {
            hotelService.incrementTimesBooked(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error incrementing times_booked for room {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}