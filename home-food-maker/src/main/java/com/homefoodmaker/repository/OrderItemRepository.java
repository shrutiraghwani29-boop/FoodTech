
package com.homefoodmaker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.order_item;

public interface OrderItemRepository extends JpaRepository<order_item, Integer> {

    List<order_item> findByOrderId(Integer orderId);

    List<order_item> findByFoodIdIn(List<Integer> foodIds);
}
