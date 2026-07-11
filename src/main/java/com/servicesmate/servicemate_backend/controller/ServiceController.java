package com.servicesmate.servicemate_backend.controller;

import com.servicesmate.servicemate_backend.model.ServiceOffer;
import com.servicesmate.servicemate_backend.repository.CategoryRepository;
import com.servicesmate.servicemate_backend.repository.ServiceOfferRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "http://localhost:5173")
public class ServiceController {

    @Autowired
    private ServiceOfferRepository serviceOfferRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // ✅ 1. GET ALL SERVICES — Admin dashboard & customer homepage
    @GetMapping
    public ResponseEntity<List<ServiceOffer>> getAllServices() {
        return ResponseEntity.ok(serviceOfferRepository.findAll());
    }

    // ✅ 2. GET SERVICES BY PROVIDER — Provider dashboard
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<ServiceOffer>> getServicesByProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(serviceOfferRepository.findByProviderId(providerId));
    }

    // ✅ 3. CREATE SERVICE — Admin adds a service
    @PostMapping
    public ResponseEntity<?> createService(@RequestBody Map<String, Object> body) {
        ServiceOffer service = new ServiceOffer();

        service.setName((String) body.get("name"));
        service.setDescription((String) body.get("description"));

        Object price = body.get("basePrice");
        if (price != null) {
            service.setBasePrice(new BigDecimal(price.toString()));
        }

        Object duration = body.get("durationMinutes");
        if (duration != null) {
            service.setDurationMinutes(Integer.parseInt(duration.toString()));
        }

        Object categoryId = body.get("categoryId");
        if (categoryId != null) {
            Long catId = Long.parseLong(categoryId.toString());
            categoryRepository.findById(catId).ifPresent(service::setCategory);
        }

        return ResponseEntity.status(201).body(serviceOfferRepository.save(service));
    }

    // ✅ 4. UPDATE SERVICE — Admin edits a service
    @PutMapping("/{id}")
    public ResponseEntity<?> updateService(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {

        ServiceOffer service = serviceOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found: " + id));

        if (body.get("name") != null)
            service.setName((String) body.get("name"));

        if (body.get("description") != null)
            service.setDescription((String) body.get("description"));

        if (body.get("basePrice") != null)
            service.setBasePrice(new BigDecimal(body.get("basePrice").toString()));

        if (body.get("durationMinutes") != null)
            service.setDurationMinutes(Integer.parseInt(body.get("durationMinutes").toString()));

        if (body.get("categoryId") != null) {
            Long catId = Long.parseLong(body.get("categoryId").toString());
            categoryRepository.findById(catId).ifPresent(service::setCategory);
        }

        return ResponseEntity.ok(serviceOfferRepository.save(service));
    }

    // ✅ 5. DELETE SERVICE — Admin removes a service
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        serviceOfferRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}