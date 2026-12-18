
package com.homefoodmaker.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.cart;
import com.homefoodmaker.repository.CartItemRepository;
import com.homefoodmaker.repository.CartRepository;

@Service
public class cartservice {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public cartservice(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    // Create or save a cart.
    public cart saveCart(cart customerCart) {

        if (customerCart == null ||
                customerCart.getCustomerId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer ID is required"
            );
        }

        // Return existing cart instead of creating a duplicate.
        cart existingCart =
                cartRepository.findByCustomerId(
                        customerCart.getCustomerId()
                ).orElse(null);

        if (existingCart != null) {
            return existingCart;
        }

        return cartRepository.save(customerCart);
    }

    // Get all carts.
    public List<cart> getAllCarts() {
        return cartRepository.findAll();
    }

    // Get cart by ID.
    public cart getCartById(Integer cartId) {

        return cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart not found"
                ));
    }

    // Get customer's cart.
    public cart getCustomerCart(Integer customerId) {

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer ID is required"
            );
        }

        return cartRepository.findByCustomerId(customerId)
                .orElse(null);
    }

    // Delete cart and its items.
    @Transactional
    public void deleteCart(Integer cartId) {

        cart customerCart = getCartById(cartId);

        cartItemRepository.deleteByCartId(cartId);

        cartRepository.delete(customerCart);
    }
}
