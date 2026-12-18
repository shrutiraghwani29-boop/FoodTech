
package com.homefoodmaker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.dto.paymentrequest;
import com.homefoodmaker.entity.payment;
import com.homefoodmaker.service.paymentservice;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/payments/order/{orderId}")
public class PaymentController {

    private final paymentservice paymentService;

    public PaymentController(paymentservice paymentService) {
        this.paymentService = paymentService;
    }

    private Integer getCustomerId(HttpSession session) {

        Object userIdAttribute = session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (!(userIdAttribute instanceof Integer userId)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        if (!"CUSTOMER".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access payments"
            );
        }

        return userId;
    }

    @PostMapping
    public payment createPayment(
            @PathVariable Integer orderId,
            @RequestBody(required = false) paymentrequest request,
            HttpSession session) {

        Integer customerId = getCustomerId(session);

        if (request == null || request.getPaymentMethod() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment method is required"
            );
        }

        return paymentService.createPayment(
                customerId,
                orderId,
                request.getPaymentMethod()
        );
    }

    @GetMapping
    public payment getPaymentByOrder(
            @PathVariable Integer orderId,
            HttpSession session) {

        Integer customerId = getCustomerId(session);

        return paymentService.getCustomerPayment(
                customerId,
                orderId
        );
    }
}
