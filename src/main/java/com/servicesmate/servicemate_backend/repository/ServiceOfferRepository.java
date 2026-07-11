package com.servicesmate.servicemate_backend.repository;

import com.servicesmate.servicemate_backend.model.ServiceOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceOfferRepository extends JpaRepository<ServiceOffer, Long> {

    // ✅ Used in GET /api/services/provider/{providerId}
    // Finds all services where provider.id = providerId
    List<ServiceOffer> findByProviderId(Long providerId);

    // ✅ Used to filter services by category
    List<ServiceOffer> findByCategoryId(Long categoryId);

    // ✅ Used to search services by name (case-insensitive)
    List<ServiceOffer> findByNameContainingIgnoreCase(String name);
}