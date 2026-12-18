
package com.homefoodmaker.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.food_category;
import com.homefoodmaker.repository.FoodCategoryRepository;

@Service
public class foodcategoryservice {

    private final FoodCategoryRepository categoryRepository;

    public foodcategoryservice(FoodCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Create or update category
    public food_category saveCategory(food_category category) {

        if (category == null ||
                category.getCategoryName() == null ||
                category.getCategoryName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category name is required"
            );
        }

        category.setCategoryName(category.getCategoryName().trim());

        return categoryRepository.save(category);
    }

    // Get all categories
    public List<food_category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get category by ID
    public food_category getCategoryById(Integer categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));
    }

    // Delete category
    public void deleteCategory(Integer categoryId) {

        food_category category = getCategoryById(categoryId);

        categoryRepository.delete(category);
    }
}
