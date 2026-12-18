
package com.homefoodmaker.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.cart;
import com.homefoodmaker.entity.cart_item;
import com.homefoodmaker.service.cartitemservice;
import com.homefoodmaker.service.cartservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/cart-items")
public class CartItemController {

    private final cartitemservice cartItemService;
    private final cartservice cartService;

    public CartItemController(
            cartitemservice cartItemService,
            cartservice cartService) {

        this.cartItemService = cartItemService;
        this.cartService = cartService;
    }

    // Get the logged-in customer's cart.
    private cart getCustomerCart(HttpSession session) {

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
                    "Only customers can access cart items"
            );
        }

        cart customerCart =
                cartService.getCustomerCart((Integer) userId);

        if (customerCart == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Please create your cart first"
            );
        }

        return customerCart;
    }

    // Add food to customer's cart.
    @PostMapping
    public ResponseEntity<cart_item> addCartItem(
            @RequestBody(required = false) cart_item item,
            HttpSession session) {

        cart customerCart = getCustomerCart(session);

        if (item == null ||
                item.getFoodId() == null ||
                item.getQuantity() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Food ID and quantity are required"
            );
        }

        cart_item savedItem = cartItemService.addCartItem(
                customerCart.getCartId(),
                item.getFoodId(),
                item.getQuantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedItem);
    }

    // Get all items in customer's cart.
    @GetMapping
    public ResponseEntity<List<cart_item>> getMyCartItems(
            HttpSession session) {

        cart customerCart = getCustomerCart(session);

        return ResponseEntity.ok(
                cartItemService.getCartItems(customerCart.getCartId())
        );
    }

    // Update cart item quantity.
    @PutMapping("/{id}")
    public ResponseEntity<cart_item> updateCartItem(
            @PathVariable Integer id,
            @RequestBody(required = false) cart_item item,
            HttpSession session) {

        cart customerCart = getCustomerCart(session);

        if (item == null || item.getQuantity() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity is required"
            );
        }

        cart_item updatedItem = cartItemService.updateQuantity(
                id,
                customerCart.getCartId(),
                item.getQuantity()
        );

        return ResponseEntity.ok(updatedItem);
    }

    // Delete item from customer's cart.
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCartItem(
            @PathVariable Integer id,
            HttpSession session) {

        cart customerCart = getCustomerCart(session);

        cartItemService.deleteCartItem(
                id,
                customerCart.getCartId()
        );

        return ResponseEntity.ok(
                Map.of("message", "Cart item removed successfully")
        );
    }

    // Calculate cart total.
    @GetMapping("/total")
    public ResponseEntity<Map<String, BigDecimal>> getCartTotal(
            HttpSession session) {

        cart customerCart = getCustomerCart(session);

        BigDecimal total = cartItemService.calculateTotal(
                customerCart.getCartId()
        );

        return ResponseEntity.ok(
                Map.of("cartTotal", total)
        );
    }
}
