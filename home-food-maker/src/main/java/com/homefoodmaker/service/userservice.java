
package com.homefoodmaker.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.user;
import com.homefoodmaker.repository.UserRepository;

@Service
public class userservice {

    private final UserRepository userRepository;

    public userservice(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all users.
    public List<user> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID.
    public user getUserById(Integer userId) {

        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid user ID"
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    // Delete user.
    public void deleteUser(Integer userId) {

        user existingUser = getUserById(userId);

        // Prevent deletion of the last Admin.
        if ("ADMIN".equals(existingUser.getRole())) {

            long adminCount = userRepository.findByRole("ADMIN").size();

            if (adminCount <= 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot delete the last Admin account"
                );
            }
        }

        userRepository.delete(existingUser);
    }

    // Update user details.
    public user updateUser(Integer userId, user updatedUser) {

        if (updatedUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User details are required"
            );
        }

        user existingUser = getUserById(userId);

        // Validate full name.
        if (updatedUser.getFullName() == null ||
                updatedUser.getFullName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name is required"
            );
        }

        // Validate email.
        if (updatedUser.getEmail() == null ||
                updatedUser.getEmail().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        String email = updatedUser.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid email address"
            );
        }

        // Check whether another user already has this email.
        userRepository.findByEmail(email).ifPresent(foundUser -> {
            if (!foundUser.getUserId().equals(userId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already registered"
                );
            }
        });

        // Validate role.
        if (updatedUser.getRole() == null ||
                updatedUser.getRole().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User role is required"
            );
        }

        String role = updatedUser.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!List.of(
                "ADMIN",
                "CUSTOMER",
                "SELLER",
                "DELIVERY_BOY"
        ).contains(role)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid user role"
            );
        }

        // Do not create additional Admin accounts through this endpoint.
        if (!"ADMIN".equals(existingUser.getRole()) &&
                "ADMIN".equals(role)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot promote users to Admin"
            );
        }

        // Keep existing Admin role and approval status unchanged.
        if ("ADMIN".equals(existingUser.getRole())) {
            role = "ADMIN";
        }

        // Validate approval status.
        String approvalStatus = updatedUser.getApprovalStatus();

        if (approvalStatus == null || approvalStatus.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Approval status is required"
            );
        }

        approvalStatus = approvalStatus
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!List.of(
                "PENDING",
                "APPROVED",
                "REJECTED"
        ).contains(approvalStatus)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid approval status"
            );
        }

        if ("ADMIN".equals(existingUser.getRole())) {
            approvalStatus = "APPROVED";
        }

        // Update user details.
        existingUser.setFullName(updatedUser.getFullName().trim());
        existingUser.setEmail(email);
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setRole(role);
        existingUser.setApprovalStatus(approvalStatus);

        // Existing password hash is deliberately preserved.

        return userRepository.save(existingUser);
    }
}
