
package com.homefoodmaker.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.delivery;
import com.homefoodmaker.entity.orders;
import com.homefoodmaker.entity.user;
import com.homefoodmaker.repository.DeliveryRepository;
import com.homefoodmaker.repository.OrdersRepository;
import com.homefoodmaker.repository.UserRepository;

@Service
public class deliveryservice {

    private final DeliveryRepository deliveryRepository;
    private final OrdersRepository ordersRepository;
    private final UserRepository userRepository;

    public deliveryservice(
            DeliveryRepository deliveryRepository,
            OrdersRepository ordersRepository,
            UserRepository userRepository) {

        this.deliveryRepository = deliveryRepository;
        this.ordersRepository = ordersRepository;
        this.userRepository = userRepository;
    }

    // Admin assigns a delivery boy.
    @Transactional
    public delivery assignDelivery(
            Integer orderId,
            Integer deliveryBoyId) {

        orders existingOrder = ordersRepository.findById(orderId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found"
            ));

        user deliveryBoy = userRepository.findById(deliveryBoyId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Delivery boy not found"
            ));

        if (!"DELIVERY_BOY".equals(deliveryBoy.getRole())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Selected user is not a delivery boy"
            );
        }

        if (!"APPROVED".equals(deliveryBoy.getApprovalStatus())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Delivery boy is not approved"
            );
        }

        delivery existingDelivery = deliveryRepository
            .findByOrderId(orderId)
            .orElseGet(delivery::new);

        String currentStatus = existingDelivery.getDeliveryStatus();

        // Prevent reassignment after pickup has started.
        if ("PICKED_UP".equals(currentStatus)
                || "IN_TRANSIT".equals(currentStatus)
                || "DELIVERED".equals(currentStatus)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot reassign a delivery after pickup has started"
            );
        }

        existingDelivery.setOrderId(existingOrder.getOrderId());
        existingDelivery.setDeliveryBoyId(deliveryBoyId);
        existingDelivery.setDeliveryStatus("ASSIGNED");

        return deliveryRepository.save(existingDelivery);
    }

    // Delivery boy views assigned deliveries.
    public List<delivery> getAssignedDeliveries(Integer deliveryBoyId) {

        return deliveryRepository.findByDeliveryBoyId(deliveryBoyId);
    }

    // Delivery boy updates delivery status.
    @Transactional
    public delivery updateDeliveryStatus(
            Integer deliveryId,
            Integer deliveryBoyId,
            String status) {

        delivery existingDelivery = deliveryRepository.findById(deliveryId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Delivery not found"
            ));

        if (!deliveryBoyId.equals(existingDelivery.getDeliveryBoyId())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You cannot update this delivery"
            );
        }

        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Delivery status is required"
            );
        }

        String newStatus = status.trim().toUpperCase();
        String currentStatus = existingDelivery.getDeliveryStatus();

        if (!newStatus.equals("PICKED_UP")
                && !newStatus.equals("IN_TRANSIT")
                && !newStatus.equals("DELIVERED")) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid delivery status"
            );
        }

        if ("DELIVERED".equals(currentStatus)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Delivery is already completed"
            );
        }

        if ("PICKED_UP".equals(newStatus)) {

            if (!"ASSIGNED".equals(currentStatus)) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery must be assigned before pickup"
                );
            }

            existingDelivery.setPickupTime(LocalDateTime.now());
        }

        if ("IN_TRANSIT".equals(newStatus)
                && !"PICKED_UP".equals(currentStatus)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Food must be picked up first"
            );
        }

        if ("DELIVERED".equals(newStatus)
                && !"IN_TRANSIT".equals(currentStatus)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Delivery must be in transit first"
            );
        }

        if ("DELIVERED".equals(newStatus)) {
            existingDelivery.setDeliveredTime(LocalDateTime.now());
        }

        existingDelivery.setDeliveryStatus(newStatus);

        return deliveryRepository.save(existingDelivery);
    }

    // Customer tracks their own order.
    public delivery trackCustomerOrder(
            Integer orderId,
            Integer customerId) {

        orders customerOrder = ordersRepository
            .findByOrderIdAndCustomerId(orderId, customerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found"
            ));

        return deliveryRepository.findByOrderId(customerOrder.getOrderId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Delivery has not been assigned yet"
            ));
    }
}
