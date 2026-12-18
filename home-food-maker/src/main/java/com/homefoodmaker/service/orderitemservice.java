
package com.homefoodmaker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.homefoodmaker.entity.order_item;
import com.homefoodmaker.repository.OrderItemRepository;

@Service
public class orderitemservice {

    private final OrderItemRepository orderItemRepository;

    public orderitemservice(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    public order_item saveOrderItem(order_item item) {
        return orderItemRepository.save(item);
    }

    public List<order_item> getAllOrderItems() {
        return orderItemRepository.findAll();
    }

    public order_item getOrderItemById(Integer id) {
        return orderItemRepository.findById(id).orElse(null);
    }

    public void deleteOrderItem(Integer id) {
        orderItemRepository.deleteById(id);
    }
}
