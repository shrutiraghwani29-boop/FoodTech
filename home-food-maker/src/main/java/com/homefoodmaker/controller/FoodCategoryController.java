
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

import com.homefoodmaker.entity.food_category;
import com.homefoodmaker.service.foodcategoryservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/categories")
public class FoodCategoryController {

    private final foodcategoryservice categoryService;

    public FoodCategoryController(foodcategoryservice categoryService) {
        this.categoryService = categoryService;
    }

    private void checkAdmin(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object role = session.getAttribute("role");

        if (userId == null || role == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        if (!"ADMIN".equals(role.toString())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can manage food categories"
            );
        }
    }

    @PostMapping
    public food_category createCategory(
            @RequestBody food_category category,
            HttpSession session) {

        checkAdmin(session);

        if (category.getCategoryName() == null ||
                category.getCategoryName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category name is required"
            );
        }

        return categoryService.saveCategory(category);
    }

    @GetMapping
    public List<food_category> getAllCategories() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public food_category getCategoryById(@PathVariable Integer id) {

        food_category category = categoryService.getCategoryById(id);

        if (category == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found"
            );
        }

        return category;
    }

    @PutMapping("/{id}")
    public food_category updateCategory(
            @PathVariable Integer id,
            @RequestBody food_category category,
            HttpSession session) {

        checkAdmin(session);

        if (category.getCategoryName() == null ||
                category.getCategoryName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category name is required"
            );
        }

        food_category existingCategory = categoryService.getCategoryById(id);

        if (existingCategory == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found"
            );
        }

        existingCategory.setCategoryName(category.getCategoryName());
        existingCategory.setDescription(category.getDescription());

        return categoryService.saveCategory(existingCategory);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(
            @PathVariable Integer id,
            HttpSession session) {

        checkAdmin(session);

        food_category existingCategory = categoryService.getCategoryById(id);

        if (existingCategory == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found"
            );
        }

        categoryService.deleteCategory(id);
    }
}
