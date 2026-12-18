
package com.homefoodmaker.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.dto.checkoutrequest;
import com.homefoodmaker.entity.orders;
import com.homefoodmaker.service.checkoutservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private final checkoutservice checkoutService;

    public OrdersController(checkoutservice checkoutService) {
        this.checkoutService = checkoutService;
    }

    private Integer getLoggedInUserId(
            HttpSession session,
            String requiredRole) {

        Object userId = session.getAttribute("userId");
        Object role = session.getAttribute("role");

        if (!(userId instanceof Integer) || role == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Please login first"
            );
        }

        if (!requiredRole.equals(role.toString())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not authorized to access this resource"
            );
        }

        return (Integer) userId;
    }

    // Customer places an order.
    @PostMapping("/checkout")
    public orders placeOrder(
            @RequestBody checkoutrequest request,
            HttpSession session) {

        Integer customerId =
            getLoggedInUserId(session, "CUSTOMER");

        if (request == null ||
                request.getDeliveryAddressId() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Delivery address is required"
            );
        }

        return checkoutService.placeOrder(
            customerId,
            request.getDeliveryAddressId()
        );
    }

    // Customer views their orders.
    @GetMapping("/my-orders")
    public List<orders> getMyOrders(HttpSession session) {

        Integer customerId =
            getLoggedInUserId(session, "CUSTOMER");

        return checkoutService.getCustomerOrders(customerId);
    }

    // Customer views one of their own orders.
    @GetMapping("/{id}")
    public orders getOrderById(
            @PathVariable Integer id,
            HttpSession session) {

        Integer customerId =
            getLoggedInUserId(session, "CUSTOMER");

        return checkoutService.getCustomerOrder(id, customerId);
    }

    // Seller views orders containing their own food.
    @GetMapping("/seller-orders")
    public List<Map<String, Object>> getSellerOrders(
            HttpSession session) {

        Integer sellerId =
            getLoggedInUserId(session, "SELLER");

        return checkoutService.getSellerOrders(sellerId);
    }
}
