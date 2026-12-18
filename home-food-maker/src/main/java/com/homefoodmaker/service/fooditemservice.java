
package com.homefoodmaker.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.food_item;
import com.homefoodmaker.entity.user;
import com.homefoodmaker.repository.FoodCategoryRepository;
import com.homefoodmaker.repository.FoodItemRepository;
import com.homefoodmaker.repository.UserRepository;

@Service
public class fooditemservice {

    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;
    private final FoodCategoryRepository categoryRepository;

    public fooditemservice(
            FoodItemRepository foodItemRepository,
            UserRepository userRepository,
            FoodCategoryRepository categoryRepository) {

        this.foodItemRepository = foodItemRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Validate food details and category.
    private void validateFoodItem(food_item item) {

        if (item == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Food details are required"
            );
        }

        if (item.getFoodName() == null ||
                item.getFoodName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Food name is required"
            );
        }

        if (item.getPrice() == null ||
                item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Food price must be greater than zero"
            );
        }

        if (item.getCategoryId() == null ||
                !categoryRepository.existsById(item.getCategoryId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a valid food category"
            );
        }

        item.setFoodName(item.getFoodName().trim());

        if (item.getIsAvailable() == null) {
            item.setIsAvailable(true);
        }
    }

    // Get all available food items for customers.
    public List<food_item> getAllFoodItems() {
        return foodItemRepository.findByIsAvailableTrue();
    }

    // Get food items belonging to a seller.
    public List<food_item> getSellerFoodItems(Integer sellerId) {
        return foodItemRepository.findBySellerId(sellerId);
    }

    // Get food item by ID.
    public food_item getFoodItemById(Integer foodId) {
        return foodItemRepository.findById(foodId).orElse(null);
    }

    // Get a seller's own food item.
    public food_item getSellerFoodItem(Integer foodId, Integer sellerId) {
        return foodItemRepository
                .findByFoodIdAndSellerId(foodId, sellerId)
                .orElse(null);
    }

    // Check whether seller is approved.
    public void checkApprovedSeller(Integer sellerId) {

        user seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller account not found"
                ));

        if (!"SELLER".equals(seller.getRole()) ||
                !"APPROVED".equals(seller.getApprovalStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your seller account is not approved"
            );
        }
    }

    // Create food for an approved seller.
    public food_item addFoodItem(food_item item, Integer sellerId) {

        checkApprovedSeller(sellerId);
        validateFoodItem(item);

        item.setSellerId(sellerId);

        return foodItemRepository.save(item);
    }

    // Update food belonging to an approved seller.
    public food_item updateSellerFoodItem(
            food_item existingItem,
            Integer sellerId) {

        checkApprovedSeller(sellerId);

        if (!sellerId.equals(existingItem.getSellerId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another seller's food"
            );
        }

        validateFoodItem(existingItem);

        return foodItemRepository.save(existingItem);
    }

    // Save food item.
    public food_item saveFoodItem(food_item item) {
        validateFoodItem(item);
        return foodItemRepository.save(item);
    }

    // Delete food item.
    public void deleteFoodItem(Integer foodId) {

        if (!foodItemRepository.existsById(foodId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Food item not found"
            );
        }

        foodItemRepository.deleteById(foodId);
    }
}
