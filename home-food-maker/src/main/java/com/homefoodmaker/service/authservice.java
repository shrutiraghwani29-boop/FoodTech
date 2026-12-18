
package com.homefoodmaker.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.dto.loginrequest;
import com.homefoodmaker.dto.registerrequest;
import com.homefoodmaker.entity.user;
import com.homefoodmaker.repository.UserRepository;

@Service
public class authservice {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-setup-key}")
    private String adminSetupKey;

    public authservice(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Validate registration details.
    private void validateRegistration(registerrequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Registration details are required"
            );
        }

        if (request.getFullName() == null ||
                request.getFullName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name is required"
            );
        }

        if (request.getEmail() == null ||
                request.getEmail().isBlank() ||
                !request.getEmail().trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid email address"
            );
        }

        if (request.getPassword() == null ||
                request.getPassword().length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters"
            );
        }
    }

    // Customer and Seller registration.
    public user register(registerrequest request) {

        validateRegistration(request);

        if (request.getRole() == null ||
                request.getRole().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Registration role is required"
            );
        }

        String role = request.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!role.equals("CUSTOMER") &&
                !role.equals("SELLER")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only Customer and Seller registration is allowed"
            );
        }

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        user newUser = new user();

        newUser.setFullName(request.getFullName().trim());
        newUser.setEmail(email);
        newUser.setPhone(request.getPhone());

        newUser.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        newUser.setRole(role);

        if (role.equals("SELLER")) {
            newUser.setApprovalStatus("PENDING");
        } else {
            newUser.setApprovalStatus("APPROVED");
        }

        return userRepository.save(newUser);
    }

    // Create the first Admin account.
    public user createInitialAdmin(
            registerrequest request,
            String setupKey) {

        if (setupKey == null ||
                adminSetupKey == null ||
                adminSetupKey.isBlank() ||
                !MessageDigest.isEqual(
                        setupKey.getBytes(StandardCharsets.UTF_8),
                        adminSetupKey.getBytes(StandardCharsets.UTF_8))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid Admin setup key"
            );
        }

        if (!userRepository.findByRole("ADMIN").isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Admin account already exists"
            );
        }

        validateRegistration(request);

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        user admin = new user();

        admin.setFullName(request.getFullName().trim());
        admin.setEmail(email);
        admin.setPhone(request.getPhone());

        admin.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        admin.setRole("ADMIN");
        admin.setApprovalStatus("APPROVED");

        return userRepository.save(admin);
    }

    // Login.
    public user login(loginrequest request) {

        if (request == null ||
                request.getEmail() == null ||
                request.getEmail().isBlank() ||
                request.getPassword() == null ||
                request.getPassword().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email and password are required"
            );
        }

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        user existingUser = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                existingUser.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        if ("PENDING".equalsIgnoreCase(
                existingUser.getApprovalStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Waiting for Admin approval"
            );
        }

        if ("REJECTED".equalsIgnoreCase(
                existingUser.getApprovalStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your account has been rejected by Admin"
            );
        }

        return existingUser;
    }
}
