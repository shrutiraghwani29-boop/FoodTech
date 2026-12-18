
package com.homefoodmaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.food_item;

public interface FoodItemRepository extends JpaRepository<food_item, Integer> {

    List<food_item> findBySellerId(Integer sellerId);

    Optional<food_item> findByFoodIdAndSellerId(
        Integer foodId,
        Integer sellerId
    );

    List<food_item> findByIsAvailableTrue();
}
