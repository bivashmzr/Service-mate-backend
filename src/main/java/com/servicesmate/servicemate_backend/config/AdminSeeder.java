package com.servicesmate.servicemate_backend.config; // Change this package name if needed to match your folder structure

import com.servicesmate.servicemate_backend.model.User;
import com.servicesmate.servicemate_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        final String adminEmail = "admin@servicemate.com";
        final String adminPlainPassword = "Admin@123";

        User admin = userRepository.findByEmail(adminEmail).orElse(null);

        if (admin == null) {
            admin = new User();
            admin.setName("Super Admin");
            admin.setEmail(adminEmail);
            admin.setRole("ADMIN");
        } else if (admin.getRole() == null || !admin.getRole().equalsIgnoreCase("ADMIN")) {
            admin.setRole("ADMIN");
        }

        // Ensure password is BCrypt and matches Admin@123
        if (admin.getPassword() == null || !passwordEncoder.matches(adminPlainPassword, admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(adminPlainPassword));
        }

        userRepository.save(admin);
        System.out.println("✅ ADMIN READY: admin@servicemate.com / Admin@123");
    }
}