
package com.homefoodmaker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.order_item;
import com.homefoodmaker.service.checkoutservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    private final checkoutservice checkoutService;

    public OrderItemController(checkoutservice checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GetMapping("/order/{orderId}")
    public List<order_item> getOrderItems(
            @PathVariable Integer orderId,
            HttpSession session) {

        Integer customerId = (Integer) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (customerId == null || !"CUSTOMER".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login as a customer"
            );
        }

        return checkoutService.getCustomerOrderItems(
                orderId,
                customerId
        );
    }
}
