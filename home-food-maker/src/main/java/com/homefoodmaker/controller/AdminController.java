
package com.homefoodmaker.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.dto.registerrequest;
import com.homefoodmaker.entity.user;
import com.homefoodmaker.service.adminservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final adminservice adminService;

    public AdminController(adminservice adminService) {
        this.adminService = adminService;
    }

    private void checkAdmin(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object role = session.getAttribute("role");

        if (!(userId instanceof Integer) || role == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Please login first"
            );
        }

        if (!"ADMIN".equals(role.toString())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Admin access required"
            );
        }
    }

    // Return safe user information without password hash.
    private Map<String, Object> safeUser(user person) {

        Map<String, Object> result = new HashMap<>();

        result.put("userId", person.getUserId());
        result.put("fullName", person.getFullName());
        result.put("email", person.getEmail());
        result.put("phone", person.getPhone());
        result.put("role", person.getRole());
        result.put("approvalStatus", person.getApprovalStatus());

        return result;
    }

    @GetMapping("/sellers")
    public ResponseEntity<List<Map<String, Object>>> getAllSellers(
            HttpSession session) {

        checkAdmin(session);

        List<Map<String, Object>> sellers = new ArrayList<>();

        for (user person : adminService.getAllSellers()) {
            sellers.add(safeUser(person));
        }

        return ResponseEntity.ok(sellers);
    }

    @GetMapping("/pending-sellers")
    public ResponseEntity<List<Map<String, Object>>> getPendingSellers(
            HttpSession session) {

        checkAdmin(session);

        List<Map<String, Object>> sellers = new ArrayList<>();

        for (user person : adminService.getPendingSellers()) {
            sellers.add(safeUser(person));
        }

        return ResponseEntity.ok(sellers);
    }

    @PutMapping("/approve-seller/{id}")
    public ResponseEntity<?> approveSeller(
            @PathVariable Integer id,
            HttpSession session) {

        checkAdmin(session);

        user seller = adminService.approveSeller(id);

        return ResponseEntity.ok(
            Map.of(
                "message", "Seller approved successfully",
                "userId", seller.getUserId(),
                "approvalStatus", seller.getApprovalStatus()
            )
        );
    }

    @PutMapping("/reject-seller/{id}")
    public ResponseEntity<?> rejectSeller(
            @PathVariable Integer id,
            HttpSession session) {

        checkAdmin(session);

        user seller = adminService.rejectSeller(id);

        return ResponseEntity.ok(
            Map.of(
                "message", "Seller rejected successfully",
                "userId", seller.getUserId(),
                "approvalStatus", seller.getApprovalStatus()
            )
        );
    }

    @PostMapping("/delivery-boys")
    public ResponseEntity<?> createDeliveryBoy(
            @RequestBody registerrequest request,
            HttpSession session) {

        checkAdmin(session);

        user deliveryBoy =
            adminService.createDeliveryBoy(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "Delivery Boy created successfully",
                "userId", deliveryBoy.getUserId(),
                "role", deliveryBoy.getRole(),
                "approvalStatus", deliveryBoy.getApprovalStatus()
            )
        );
    }

    @GetMapping("/delivery-boys")
    public ResponseEntity<List<Map<String, Object>>> getAllDeliveryBoys(
            HttpSession session) {

        checkAdmin(session);

        List<Map<String, Object>> deliveryBoys = new ArrayList<>();

        for (user person : adminService.getAllDeliveryBoys()) {
            deliveryBoys.add(safeUser(person));
        }

        return ResponseEntity.ok(deliveryBoys);
    }
}
