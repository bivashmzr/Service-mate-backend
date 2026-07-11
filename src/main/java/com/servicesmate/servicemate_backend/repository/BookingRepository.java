package com.servicesmate.servicemate_backend.repository;

import com.servicesmate.servicemate_backend.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // For the Customer App
    List<Booking> findByUserId(Long userId);

    // For the Provider Dashboard
    List<Booking> findByProviderId(Long providerId);
}