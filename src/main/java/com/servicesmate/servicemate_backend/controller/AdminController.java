package com.servicesmate.servicemate_backend.controller;

import com.servicesmate.servicemate_backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private ServiceOfferRepository serviceOfferRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ProviderRepository providerRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ReviewRepository reviewRepository;

    // 1. Overview Panel Stats
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("services", serviceOfferRepository.count());
        stats.put("categories", categoryRepository.count());
        stats.put("providers", providerRepository.count());
        stats.put("bookings", bookingRepository.count());
        return ResponseEntity.ok(stats);
    }

    // 2. Users Panel (Fetch all users)
    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // 🌟 NEW: Update User Role (This connects to your React dropdown!)
    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        com.servicesmate.servicemate_backend.model.User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(body.get("role"));
        userRepository.save(user);

        // Sending back a nice JSON confirmation
        return ResponseEntity.ok().body(Map.of("message", "Role updated successfully to " + body.get("role")));
    }

    // 3. Bookings Panel
    @GetMapping("/bookings")
    public ResponseEntity<?> getBookings() {
        return ResponseEntity.ok(bookingRepository.findAll());
    }

    // 4. Reviews Panel
    @GetMapping("/reviews")
    public ResponseEntity<?> getReviews() {
        return ResponseEntity.ok(reviewRepository.findAll());
    }
}