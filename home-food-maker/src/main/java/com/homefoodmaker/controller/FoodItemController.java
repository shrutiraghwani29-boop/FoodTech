
package com.homefoodmaker.controller;

import java.util.List;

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

import com.homefoodmaker.entity.food_item;
import com.homefoodmaker.service.fooditemservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/food-items")
public class FoodItemController {

    private final fooditemservice foodItemService;

    public FoodItemController(fooditemservice foodItemService) {
        this.foodItemService = foodItemService;
    }

    private Integer getLoggedInUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (!(userId instanceof Integer)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        return (Integer) userId;
    }

    private String getRole(HttpSession session) {

        Object role = session.getAttribute("role");

        if (role == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        return role.toString();
    }

    private void checkRole(HttpSession session, String expectedRole) {

        if (!expectedRole.equals(getRole(session))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }
    }

    // Only approved sellers can add food.
    @PostMapping
    public ResponseEntity<food_item> createFoodItem(
            @RequestBody food_item item,
            HttpSession session) {

        checkRole(session, "SELLER");

        Integer sellerId = getLoggedInUserId(session);

        food_item savedItem =
                foodItemService.addFoodItem(item, sellerId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedItem);
    }

    // Customers can view available food.
    @GetMapping
    public List<food_item> getAllFoodItems() {
        return foodItemService.getAllFoodItems();
    }

    // Seller can view their own food.
    @GetMapping("/my-food")
    public ResponseEntity<List<food_item>> getMyFood(
            HttpSession session) {

        checkRole(session, "SELLER");

        Integer sellerId = getLoggedInUserId(session);

        return ResponseEntity.ok(
                foodItemService.getSellerFoodItems(sellerId)
        );
    }

    // Get food item by ID.
    @GetMapping("/{id}")
    public ResponseEntity<food_item> getFoodItemById(
            @PathVariable Integer id) {

        food_item item = foodItemService.getFoodItemById(id);

        if (item == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Food item not found"
            );
        }

        if (!Boolean.TRUE.equals(item.getIsAvailable())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Food item is not available"
            );
        }

        return ResponseEntity.ok(item);
    }

    // Seller can update own food; Admin can update any food.
    @PutMapping("/{id}")
    public ResponseEntity<food_item> updateFoodItem(
            @PathVariable Integer id,
            @RequestBody food_item item,
            HttpSession session) {

        String role = getRole(session);

        food_item existingItem =
                foodItemService.getFoodItemById(id);

        if (existingItem == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Food item not found"
            );
        }

        // Preserve original seller ID.
        // Never accept seller ID from update request.
        if ("SELLER".equals(role)) {

            Integer sellerId = getLoggedInUserId(session);

            if (!sellerId.equals(existingItem.getSellerId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot update another seller's food"
                );
            }

            existingItem.setCategoryId(item.getCategoryId());
            existingItem.setFoodName(item.getFoodName());
            existingItem.setDescription(item.getDescription());
            existingItem.setPrice(item.getPrice());
            existingItem.setImageUrl(item.getImageUrl());
            existingItem.setIsAvailable(item.getIsAvailable());

            return ResponseEntity.ok(
                    foodItemService.updateSellerFoodItem(
                            existingItem,
                            sellerId
                    )
            );
        }

        if ("ADMIN".equals(role)) {

            existingItem.setCategoryId(item.getCategoryId());
            existingItem.setFoodName(item.getFoodName());
            existingItem.setDescription(item.getDescription());
            existingItem.setPrice(item.getPrice());
            existingItem.setImageUrl(item.getImageUrl());
            existingItem.setIsAvailable(item.getIsAvailable());

            return ResponseEntity.ok(
                    foodItemService.saveFoodItem(existingItem)
            );
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied"
        );
    }

    // Seller can delete own food; Admin can delete any food.
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFoodItem(
            @PathVariable Integer id,
            HttpSession session) {

        String role = getRole(session);

        food_item existingItem =
                foodItemService.getFoodItemById(id);

        if (existingItem == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Food item not found"
            );
        }

        if ("SELLER".equals(role)) {

            Integer sellerId = getLoggedInUserId(session);

            if (!sellerId.equals(existingItem.getSellerId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot delete another seller's food"
                );
            }

            foodItemService.checkApprovedSeller(sellerId);

        } else if (!"ADMIN".equals(role)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        foodItemService.deleteFoodItem(id);

        return ResponseEntity.ok(
                "Food item deleted successfully"
        );
    }
}
