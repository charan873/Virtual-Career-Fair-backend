package com.vcf.virtual_career_fair_backend.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vcf.virtual_career_fair_backend.model.AuthResponse;
import com.vcf.virtual_career_fair_backend.model.LoginRequest;
import com.vcf.virtual_career_fair_backend.model.User;
import com.vcf.virtual_career_fair_backend.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public AuthResponse registerUser(User user) {
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return new AuthResponse(false, "Name is required");
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return new AuthResponse(false, "Email is required");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return new AuthResponse(false, "Password is required");
        }

        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("STUDENT");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            return new AuthResponse(false, "Email already registered");
        }

        user.setRole(user.getRole().toUpperCase());

        User savedUser = userRepository.save(user);

        return new AuthResponse(
            true,
            "Registration successful",
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getRole()
        );
    }

    public AuthResponse loginUser(LoginRequest loginRequest) {
        if (loginRequest.getEmail() == null || loginRequest.getEmail().trim().isEmpty()) {
            return new AuthResponse(false, "Email is required");
        }

        if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
            return new AuthResponse(false, "Password is required");
        }

        Optional<User> optionalUser = userRepository.findByEmail(loginRequest.getEmail());

        if (optionalUser.isEmpty()) {
            return new AuthResponse(false, "User not found");
        }

        User user = optionalUser.get();

        if (!user.getPassword().equals(loginRequest.getPassword())) {
            return new AuthResponse(false, "Invalid password");
        }

        if (loginRequest.getRole() != null && !loginRequest.getRole().trim().isEmpty()) {
            String requestedRole = loginRequest.getRole().toUpperCase();
            if (!user.getRole().equalsIgnoreCase(requestedRole)) {
                return new AuthResponse(false, "Role mismatch");
            }
        }

        return new AuthResponse(
            true,
            "Login successful",
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole()
        );
    }
}