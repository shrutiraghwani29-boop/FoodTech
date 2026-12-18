
package com.homefoodmaker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.food_category;

public interface FoodCategoryRepository extends JpaRepository<food_category, Integer> {

}
