package com.servicesmate.servicemate_backend.controller;

import com.servicesmate.servicemate_backend.model.Provider;
import com.servicesmate.servicemate_backend.model.ServiceOffer;
import com.servicesmate.servicemate_backend.repository.ProviderRepository;
import com.servicesmate.servicemate_backend.repository.ServiceOfferRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/providers")
@CrossOrigin(origins = "http://localhost:5173")
public class ProviderController {

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private ServiceOfferRepository serviceOfferRepository;

    // 1. GET /api/providers (Get all providers for the search page)
    @GetMapping
    public ResponseEntity<List<Provider>> getAllProviders() {
        return ResponseEntity.ok(providerRepository.findAll());
    }

    /** Current user's provider row (JWT email must match providers.email). */
    @GetMapping("/me")
    public ResponseEntity<Provider> getMyProvider(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        String email = authentication.getName();
        return providerRepository.findByEmailIgnoreCase(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 2. GET /api/providers/{id} (Get a specific provider's profile)
    @GetMapping("/{id}")
    public ResponseEntity<Provider> getProviderById(@PathVariable Long id) {
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Provider not found"));
        return ResponseEntity.ok(provider);
    }

    // 3. GET /api/providers/{id}/services (Get the specific services they offer for the pricing list)
    @GetMapping("/{id}/services")
    public ResponseEntity<List<ServiceOffer>> getProviderServices(@PathVariable Long id) {
        return ResponseEntity.ok(serviceOfferRepository.findByProviderId(id));
    }

    // 4. PUT /api/providers/{id} (Admin updates provider profile details)
    @PutMapping("/{id}")
    public ResponseEntity<Provider> updateProvider(@PathVariable Long id, @RequestBody Provider payload) {
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        provider.setName(payload.getName());
        provider.setEmail(payload.getEmail());
        provider.setPhone(payload.getPhone());
        provider.setDescription(payload.getDescription());
        provider.setLocation(payload.getLocation());
        provider.setRating(payload.getRating());
        provider.setExperience(payload.getExperience());
        provider.setVerified(payload.getVerified());
        provider.setImageUrl(payload.getImageUrl());

        return ResponseEntity.ok(providerRepository.save(provider));
    }
}