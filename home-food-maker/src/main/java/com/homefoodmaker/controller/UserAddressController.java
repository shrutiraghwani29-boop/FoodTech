package com.homefoodmaker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.user_address;
import com.homefoodmaker.service.useraddressservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/addresses")
public class UserAddressController {

    private final useraddressservice addressService;

    public UserAddressController(useraddressservice addressService) {
        this.addressService = addressService;
    }

    private Integer getCustomerId(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object role = session.getAttribute("role");

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first."
            );
        }

        if (!"CUSTOMER".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can manage addresses."
            );
        }

        return (Integer) userId;
    }

    // Add address
    @PostMapping
    public user_address createAddress(
            @RequestBody user_address address,
            HttpSession session
    ) {
        Integer userId = getCustomerId(session);

        return addressService.saveAddress(address, userId);
    }

    // Get customer's addresses
    @GetMapping
    public List<user_address> getAllAddresses(HttpSession session) {

        Integer userId = getCustomerId(session);

        return addressService.getAllAddresses(userId);
    }

    // Get one address
    @GetMapping("/{id}")
    public user_address getAddressById(
            @PathVariable Integer id,
            HttpSession session
    ) {
        Integer userId = getCustomerId(session);

        return addressService.getAddressById(id, userId);
    }

    // Delete address
    @DeleteMapping("/{id}")
    public void deleteAddress(
            @PathVariable Integer id,
            HttpSession session
    ) {
        Integer userId = getCustomerId(session);

        addressService.deleteAddress(id, userId);
    }

    // Update address
    @PutMapping("/{id}")
    public user_address updateAddress(
            @PathVariable Integer id,
            @RequestBody user_address updatedAddress,
            HttpSession session
    ) {
        Integer userId = getCustomerId(session);

        return addressService.updateAddress(
                id,
                updatedAddress,
                userId
        );
    }
}