package com.servicesmate.servicemate_backend.controller;

import com.servicesmate.servicemate_backend.model.User;
import com.servicesmate.servicemate_backend.service.AuthService;
import com.servicesmate.servicemate_backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signup")
    public ResponseEntity<?> register(@RequestBody User user) {
        User savedUser = authService.register(user);
        return ResponseEntity.ok(savedUser);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        Map<String, Object> response = authService.login(user);
        return ResponseEntity.ok(response);
    }

    // ✅ ADDED: The Google Login Endpoint
    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody Map<String, String> data) {
        String idToken = data.get("token");

        // Basic validation
        if (idToken == null || idToken.isEmpty()) {
            return ResponseEntity.badRequest().body("Token is missing");
        }

        try {
            // Pass the token to AuthService to verify with Google and generate your JWT
            Map<String, Object> response = authService.processGoogleLogin(idToken);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Google Authentication Failed: " + e.getMessage());
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }
}