package com.servicesmate.servicemate_backend.repository;

import com.servicesmate.servicemate_backend.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {
    Optional<Provider> findByEmailIgnoreCase(String email);
}