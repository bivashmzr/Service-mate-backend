package com.servicesmate.servicemate_backend.controller;

import com.servicesmate.servicemate_backend.model.Booking;
import com.servicesmate.servicemate_backend.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    // ✅ 1. CREATE BOOKING (Your code - Perfect!)
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        Booking savedBooking = bookingRepository.save(booking);
        return ResponseEntity.ok(savedBooking);
    }

    // ✅ 2. GET USER BOOKINGS (Your code - Perfect for Customer App!)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getUserBookings(@PathVariable Long userId) {
        List<Booking> userBookings = bookingRepository.findByUserId(userId);
        return ResponseEntity.ok(userBookings);
    }

    // 🚀 3. ADMIN DASHBOARD ENDPOINT: Get literally everything
    @GetMapping("/all")
    public ResponseEntity<List<Booking>> getAllBookingsForAdmin() {
        return ResponseEntity.ok(bookingRepository.findAll());
    }

    // 🚀 4. PROVIDER DASHBOARD ENDPOINT: Get only bookings for this specific provider
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Booking>> getBookingsForProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(bookingRepository.findByProviderId(providerId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateBookingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        String st = body.get("status");
        if (st != null && !st.isBlank()) {
            booking.setStatus(st.trim().toUpperCase());
        }
        return ResponseEntity.ok(bookingRepository.save(booking));
    }
}