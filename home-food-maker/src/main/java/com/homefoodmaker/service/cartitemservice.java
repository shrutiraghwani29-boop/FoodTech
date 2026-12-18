
package com.homefoodmaker.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.cart_item;
import com.homefoodmaker.entity.food_item;
import com.homefoodmaker.repository.CartItemRepository;
import com.homefoodmaker.repository.CartRepository;
import com.homefoodmaker.repository.FoodItemRepository;

@Service
public class cartitemservice {

    private final CartItemRepository cartItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final CartRepository cartRepository;

    public cartitemservice(
            CartItemRepository cartItemRepository,
            FoodItemRepository foodItemRepository,
            CartRepository cartRepository) {

        this.cartItemRepository = cartItemRepository;
        this.foodItemRepository = foodItemRepository;
        this.cartRepository = cartRepository;
    }

    // Validate cart and get food.
    private food_item validateCartAndFood(Integer cartId, Integer foodId) {

        if (cartId == null || !cartRepository.existsById(cartId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cart not found"
            );
        }

        if (foodId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Food ID is required"
            );
        }

        food_item food = foodItemRepository.findById(foodId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Food item not found"
                ));

        if (!Boolean.TRUE.equals(food.getIsAvailable())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Food item is unavailable"
            );
        }

        if (food.getPrice() == null ||
                food.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid food price"
            );
        }

        return food;
    }

    // Add food to cart.
    @Transactional
    public cart_item addCartItem(
            Integer cartId,
            Integer foodId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        food_item food = validateCartAndFood(cartId, foodId);

        cart_item item = cartItemRepository
                .findByCartIdAndFoodId(cartId, foodId)
                .orElse(null);

        if (item != null) {

            item.setQuantity(item.getQuantity() + quantity);
            item.setPrice(food.getPrice());

        } else {

            item = new cart_item();

            item.setCartId(cartId);
            item.setFoodId(foodId);
            item.setQuantity(quantity);
            item.setPrice(food.getPrice());
        }

        return cartItemRepository.save(item);
    }

    // Get cart items.
    public List<cart_item> getCartItems(Integer cartId) {

        if (cartId == null || !cartRepository.existsById(cartId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cart not found"
            );
        }

        return cartItemRepository.findByCartId(cartId);
    }

    // Get cart item by ID.
    public cart_item getCartItemById(Integer id) {

        return cartItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));
    }

    // Update quantity and refresh price.
    public cart_item updateQuantity(
            Integer itemId,
            Integer cartId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        cart_item item = cartItemRepository
                .findByCartItemIdAndCartId(itemId, cartId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        food_item food = validateCartAndFood(cartId, item.getFoodId());

        item.setQuantity(quantity);
        item.setPrice(food.getPrice());

        return cartItemRepository.save(item);
    }

    // Calculate cart total.
    public BigDecimal calculateTotal(Integer cartId) {

        List<cart_item> items = getCartItems(cartId);

        BigDecimal total = BigDecimal.ZERO;

        for (cart_item item : items) {

            if (item.getPrice() == null ||
                    item.getQuantity() == null ||
                    item.getQuantity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid cart item"
                );
            }

            BigDecimal itemTotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(itemTotal);
        }

        return total;
    }

    // Delete an item only from the specified cart.
    public void deleteCartItem(Integer itemId, Integer cartId) {

        cart_item item = cartItemRepository
                .findByCartItemIdAndCartId(itemId, cartId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        cartItemRepository.delete(item);
    }
}
