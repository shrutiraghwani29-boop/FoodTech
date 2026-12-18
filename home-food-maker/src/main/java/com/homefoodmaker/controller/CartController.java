
package com.homefoodmaker.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.cart;
import com.homefoodmaker.service.cartservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final cartservice cartService;

    public CartController(cartservice cartService) {
        this.cartService = cartService;
    }

    // Check customer login and role.
    private Integer getCustomerId(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object role = session.getAttribute("role");

        if (!(userId instanceof Integer) || role == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        if (!"CUSTOMER".equals(role.toString())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access carts"
            );
        }

        return (Integer) userId;
    }

    // Get customer's cart.
    @GetMapping("/my-cart")
    public ResponseEntity<?> getMyCart(HttpSession session) {

        Integer customerId = getCustomerId(session);

        cart customerCart = cartService.getCustomerCart(customerId);

        if (customerCart == null) {
            return ResponseEntity.ok(
                    Map.of("message", "Your cart is empty")
            );
        }

        return ResponseEntity.ok(customerCart);
    }

    // Create or retrieve customer's existing cart.
    @PostMapping
    public ResponseEntity<cart> createCart(HttpSession session) {

        Integer customerId = getCustomerId(session);

        cart newCart = new cart();
        newCart.setCustomerId(customerId);

        cart savedCart = cartService.saveCart(newCart);

        return ResponseEntity.ok(savedCart);
    }

    // Delete customer's cart and its items.
    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteMyCart(
            HttpSession session) {

        Integer customerId = getCustomerId(session);

        cart customerCart = cartService.getCustomerCart(customerId);

        if (customerCart == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cart not found"
            );
        }

        cartService.deleteCart(customerCart.getCartId());

        return ResponseEntity.ok(
                Map.of("message", "Cart deleted successfully")
        );
    }
}
