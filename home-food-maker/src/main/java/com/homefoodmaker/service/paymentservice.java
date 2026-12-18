
package com.homefoodmaker.service;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.orders;
import com.homefoodmaker.entity.payment;
import com.homefoodmaker.repository.OrdersRepository;
import com.homefoodmaker.repository.PaymentRepository;

@Service
public class paymentservice {

    private final PaymentRepository paymentRepository;
    private final OrdersRepository ordersRepository;

    public paymentservice(
            PaymentRepository paymentRepository,
            OrdersRepository ordersRepository) {

        this.paymentRepository = paymentRepository;
        this.ordersRepository = ordersRepository;
    }

    @Transactional
    public payment createPayment(
            Integer customerId,
            Integer orderId,
            String paymentMethod) {

        if (customerId == null || orderId == null || orderId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid customer or order ID"
            );
        }

        // Verify that the order belongs to this customer.
        orders customerOrder = ordersRepository
                .findByOrderIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment method is required"
            );
        }

        String method = paymentMethod.trim().toUpperCase();

        if (!method.equals("COD")
                && !method.equals("UPI")
                && !method.equals("CARD")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment method"
            );
        }

        // Prevent duplicate payment records.
        if (paymentRepository.findByOrderId(orderId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment already exists for this order"
            );
        }

        BigDecimal orderAmount = customerOrder.getTotalAmount();

        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order amount"
            );
        }

        payment newPayment = new payment();

        newPayment.setOrderId(customerOrder.getOrderId());
        newPayment.setAmount(orderAmount);
        newPayment.setPaymentMethod(method);
        newPayment.setPaymentStatus("PENDING");

        return paymentRepository.save(newPayment);
    }

    @Transactional(readOnly = true)
    public payment getCustomerPayment(
            Integer customerId,
            Integer orderId) {

        if (customerId == null || orderId == null || orderId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid customer or order ID"
            );
        }

        // Verify order ownership before returning payment information.
        orders customerOrder = ordersRepository
                .findByOrderIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return paymentRepository
                .findByOrderId(customerOrder.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));
    }
}
