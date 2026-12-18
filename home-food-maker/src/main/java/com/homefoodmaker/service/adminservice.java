
package com.homefoodmaker.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.dto.registerrequest;
import com.homefoodmaker.entity.user;
import com.homefoodmaker.repository.UserRepository;

@Service
public class adminservice {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public adminservice(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Get all sellers.
    public List<user> getAllSellers() {
        return userRepository.findByRole("SELLER");
    }

    // Get pending sellers.
    public List<user> getPendingSellers() {
        return userRepository.findByRoleAndApprovalStatus(
            "SELLER", "PENDING"
        );
    }

    // Approve seller.
    public user approveSeller(Integer userId) {

        user seller = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Seller not found"
            ));

        if (!"SELLER".equals(seller.getRole())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This user is not a seller"
            );
        }

        seller.setApprovalStatus("APPROVED");

        return userRepository.save(seller);
    }

    // Reject seller.
    public user rejectSeller(Integer userId) {

        user seller = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Seller not found"
            ));

        if (!"SELLER".equals(seller.getRole())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This user is not a seller"
            );
        }

        seller.setApprovalStatus("REJECTED");

        return userRepository.save(seller);
    }

    // Create delivery boy.
    public user createDeliveryBoy(registerrequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Request data is required"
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
                request.getEmail().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Email is required"
            );
        }

        if (request.getPassword() == null ||
                request.getPassword().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Password is required"
            );
        }

        String email = request.getEmail().trim();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already registered"
            );
        }

        user deliveryBoy = new user();

        deliveryBoy.setFullName(request.getFullName().trim());
        deliveryBoy.setEmail(email);
        deliveryBoy.setPhone(request.getPhone());

        deliveryBoy.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );

        deliveryBoy.setRole("DELIVERY_BOY");
        deliveryBoy.setApprovalStatus("APPROVED");

        return userRepository.save(deliveryBoy);
    }

    // Get all delivery boys.
    public List<user> getAllDeliveryBoys() {
        return userRepository.findByRole("DELIVERY_BOY");
    }
}
