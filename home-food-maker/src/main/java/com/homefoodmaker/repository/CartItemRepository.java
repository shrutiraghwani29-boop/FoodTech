
package com.homefoodmaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.cart_item;

public interface CartItemRepository extends JpaRepository<cart_item, Integer> {

    List<cart_item> findByCartId(Integer cartId);

    Optional<cart_item> findByCartIdAndFoodId(
            Integer cartId,
            Integer foodId
    );

    Optional<cart_item> findByCartItemIdAndCartId(
            Integer cartItemId,
            Integer cartId
    );

    void deleteByCartId(Integer cartId);
}
