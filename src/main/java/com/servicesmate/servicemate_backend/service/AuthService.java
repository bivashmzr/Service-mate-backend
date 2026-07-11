package com.servicesmate.servicemate_backend.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.servicesmate.servicemate_backend.model.User;
import com.servicesmate.servicemate_backend.repository.ProviderRepository;
import com.servicesmate.servicemate_backend.repository.UserRepository;
import com.servicesmate.servicemate_backend.jwt.JwtUtil;

// ✅ NEW GOOGLE IMPORTS
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ProviderRepository providerRepository;

    private void attachProviderId(User u) {
        if (u == null || u.getRole() == null) return;
        if (!"PROVIDER".equalsIgnoreCase(u.getRole())) return;
        if (u.getEmail() == null) return;
        providerRepository.findByEmailIgnoreCase(u.getEmail().trim())
                .ifPresent(p -> u.setProviderId(p.getId()));
    }

    // ✅ REGISTER
    public User register(User user){

        if(userRepository.findByEmail(user.getEmail()).isPresent()){
            throw new RuntimeException("Email already registered");
        }

        user.setEmail(user.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        String role = user.getRole();
        if (role == null || role.isBlank()) {
            user.setRole("CUSTOMER");
        } else {
            String r = role.trim().toUpperCase();
            if (r.equals("CUSTOMER") || r.equals("PROVIDER") || r.equals("ADMIN")) {
                user.setRole(r);
            } else {
                user.setRole("CUSTOMER");
            }
        }

        return userRepository.save(user);
    }

    // ✅ LOGIN (RETURN TOKEN + USER)
    public Map<String, Object> login(User user){

        User existingUser = userRepository
                .findByEmail(user.getEmail().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if(!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())){
            throw new RuntimeException("Invalid email or password");
        }

        // ✅ Generate JWT
        String token = jwtUtil.generateToken(existingUser.getEmail());

        attachProviderId(existingUser);

        // ✅ Response
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", existingUser);

        return response;
    }

    // ✅ NEW: GOOGLE LOGIN LOGIC
    public Map<String, Object> processGoogleLogin(String idTokenString) throws Exception {

        // 1. Set up the Google Token Verifier
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(Collections.singletonList("589995682438-9u6gu265ilka45cns6b7jq2clepuj9cs.apps.googleusercontent.com"))
                .build();

        // 2. Verify the token with Google
        GoogleIdToken idToken = verifier.verify(idTokenString);

        if (idToken != null) {
            GoogleIdToken.Payload payload = idToken.getPayload();

            // ✅ Extract email, name, AND the new picture URL
            String email = payload.getEmail();
            String name = (String) payload.get("name");
            String pictureUrl = (String) payload.get("picture");

            // 3. Check if user exists. If not, create them!
            User user = userRepository.findByEmail(email).orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setName(name);
                newUser.setProfilePicture(pictureUrl); // ✅ Save picture for new users
                newUser.setRole("CUSTOMER"); // Default role
                // No password needed for Google users
                return userRepository.save(newUser);
            });

            // ✅ 3.5 Update the picture in our database if they changed it on Google!
            if (pictureUrl != null && !pictureUrl.equals(user.getProfilePicture())) {
                user.setProfilePicture(pictureUrl);
                userRepository.save(user);
            }

            // 4. Generate your Spring Boot JWT
            String token = jwtUtil.generateToken(user.getEmail());

            attachProviderId(user);

            // 5. Return the response
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", user);

            return response;

        } else {
            throw new RuntimeException("Invalid Google ID token.");
        }
    }
}