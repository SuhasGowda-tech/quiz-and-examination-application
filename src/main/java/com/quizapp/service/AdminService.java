
package com.quizapp.service;

import com.quizapp.model.Admin;
import com.quizapp.repository.AdminRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.admin.registration-code}")
    private String adminRegistrationCode;

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // ADMIN REGISTRATION
    public void registerAdmin(String username, String email,
                              String password, String accessCode) {

        // Verify the special college access code
        if (accessCode == null ||
                !adminRegistrationCode.equals(accessCode.trim())) {
            throw new IllegalArgumentException("Invalid Admin Access Code!");
        }

        // Allow only the first admin to register
        if (adminRepository.count() > 0) {
            throw new IllegalArgumentException(
                    "Admin registration is already closed!");
        }

        // Check whether email already exists
        if (adminRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Admin already exists!");
        }

        // Encrypt password
        String encodedPassword = passwordEncoder.encode(password);

        Admin admin = new Admin(username, email, encodedPassword);

        adminRepository.save(admin);
    }

    // ADMIN LOGIN
    public Optional<Admin> loginAdmin(String email, String password) {

        Optional<Admin> admin = adminRepository.findByEmail(email);

        if (admin.isPresent() &&
                passwordEncoder.matches(
                        password, admin.get().getPassword())) {
            return admin;
        }

        return Optional.empty();
    }
}
