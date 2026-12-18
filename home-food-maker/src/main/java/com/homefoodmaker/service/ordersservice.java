
package com.homefoodmaker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.homefoodmaker.entity.orders;
import com.homefoodmaker.repository.OrdersRepository;

@Service
public class ordersservice {

    private final OrdersRepository ordersRepository;

    public ordersservice(OrdersRepository ordersRepository) {
        this.ordersRepository = ordersRepository;
    }

    public orders saveOrder(orders order) {
        return ordersRepository.save(order);
    }

    public List<orders> getAllOrders() {
        return ordersRepository.findAll();
    }

    public orders getOrderById(Integer id) {
        return ordersRepository.findById(id).orElse(null);
    }

    public void deleteOrder(Integer id) {
        ordersRepository.deleteById(id);
    }
}
