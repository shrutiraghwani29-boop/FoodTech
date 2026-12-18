
package com.homefoodmaker.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.homefoodmaker.dto.loginrequest;
import com.homefoodmaker.dto.registerrequest;
import com.homefoodmaker.entity.user;
import com.homefoodmaker.service.authservice;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final authservice authService;

    public AuthController(authservice authService) {
        this.authService = authService;
    }

    // Customer and Seller registration.
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody registerrequest request) {

        user newUser = authService.register(request);

        return ResponseEntity.ok(
            Map.of(
                "message", "Registration successful",
                "userId", newUser.getUserId(),
                "role", newUser.getRole(),
                "approvalStatus", newUser.getApprovalStatus()
            )
        );
    }

    // Initial Admin registration.
    @PostMapping("/admin/setup")
    public ResponseEntity<?> createAdmin(
            @RequestBody registerrequest request,
            @RequestHeader("X-Admin-Setup-Key") String setupKey) {

        user admin = authService.createInitialAdmin(
            request, setupKey
        );

        return ResponseEntity.ok(
            Map.of(
                "message", "Admin account created successfully",
                "userId", admin.getUserId(),
                "role", admin.getRole(),
                "approvalStatus", admin.getApprovalStatus()
            )
        );
    }

    // Login.
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody loginrequest request,
            HttpServletRequest httpRequest) {

        user loggedInUser = authService.login(request);

        // Invalidate the previous session, if one exists.
        HttpSession oldSession = httpRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Create a fresh session.
        HttpSession newSession = httpRequest.getSession(true);

        newSession.setAttribute("userId", loggedInUser.getUserId());
        newSession.setAttribute("role", loggedInUser.getRole());
        newSession.setAttribute("email", loggedInUser.getEmail());

        return ResponseEntity.ok(
            Map.of(
                "message", "Login successful",
                "userId", loggedInUser.getUserId(),
                "name", loggedInUser.getFullName(),
                "role", loggedInUser.getRole()
            )
        );
    }

    // Logout.
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
            Map.of("message", "Logout successful")
        );
    }
}
