
package com.homefoodmaker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.dto.assigndeliveryrequest;
import com.homefoodmaker.dto.deliverystatusrequest;
import com.homefoodmaker.entity.delivery;
import com.homefoodmaker.service.deliveryservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final deliveryservice deliveryService;

    public DeliveryController(deliveryservice deliveryService) {
        this.deliveryService = deliveryService;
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

    // Admin assigns delivery boy.
    @PostMapping("/assign")
    public delivery assignDelivery(
            @RequestBody assigndeliveryrequest request,
            HttpSession session) {

        getLoggedInUserId(session, "ADMIN");

        if (request == null ||
                request.getOrderId() == null ||
                request.getDeliveryBoyId() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Order ID and delivery boy ID are required"
            );
        }

        return deliveryService.assignDelivery(
            request.getOrderId(),
            request.getDeliveryBoyId()
        );
    }

    // Delivery boy views assigned deliveries.
    @GetMapping("/my-deliveries")
    public List<delivery> getMyDeliveries(HttpSession session) {

        Integer deliveryBoyId =
            getLoggedInUserId(session, "DELIVERY_BOY");

        return deliveryService.getAssignedDeliveries(deliveryBoyId);
    }

    // Delivery boy updates delivery status.
    @PutMapping("/{id}/status")
    public delivery updateDeliveryStatus(
            @PathVariable Integer id,
            @RequestBody deliverystatusrequest request,
            HttpSession session) {

        Integer deliveryBoyId =
            getLoggedInUserId(session, "DELIVERY_BOY");

        if (request == null ||
                request.getDeliveryStatus() == null ||
                request.getDeliveryStatus().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Delivery status is required"
            );
        }

        return deliveryService.updateDeliveryStatus(
            id,
            deliveryBoyId,
            request.getDeliveryStatus()
        );
    }

    // Customer tracks their own order.
    @GetMapping("/track/{orderId}")
    public delivery trackOrder(
            @PathVariable Integer orderId,
            HttpSession session) {

        Integer customerId =
            getLoggedInUserId(session, "CUSTOMER");

        return deliveryService.trackCustomerOrder(
            orderId,
            customerId
        );
    }
}
