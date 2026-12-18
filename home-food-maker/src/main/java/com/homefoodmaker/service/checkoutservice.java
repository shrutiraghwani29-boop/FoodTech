
package com.homefoodmaker.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.cart;
import com.homefoodmaker.entity.cart_item;
import com.homefoodmaker.entity.food_item;
import com.homefoodmaker.entity.order_item;
import com.homefoodmaker.entity.orders;
import com.homefoodmaker.entity.user_address;
import com.homefoodmaker.repository.CartItemRepository;
import com.homefoodmaker.repository.CartRepository;
import com.homefoodmaker.repository.FoodItemRepository;
import com.homefoodmaker.repository.OrderItemRepository;
import com.homefoodmaker.repository.OrdersRepository;
import com.homefoodmaker.repository.UserAddressRepository;

@Service
public class checkoutservice {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrdersRepository ordersRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserAddressRepository userAddressRepository;
    private final FoodItemRepository foodItemRepository;

    public checkoutservice(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            OrdersRepository ordersRepository,
            OrderItemRepository orderItemRepository,
            UserAddressRepository userAddressRepository,
            FoodItemRepository foodItemRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.ordersRepository = ordersRepository;
        this.orderItemRepository = orderItemRepository;
        this.userAddressRepository = userAddressRepository;
        this.foodItemRepository = foodItemRepository;
    }

    // Customer places an order.
    @Transactional
    public orders placeOrder(Integer customerId, Integer addressId) {

        user_address address = userAddressRepository
            .findByAddressIdAndUserId(addressId, customerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid delivery address"
            ));

        cart customerCart = cartRepository
            .findByCustomerId(customerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cart not found"
            ));

        List<cart_item> cartItems =
            cartItemRepository.findByCartId(customerCart.getCartId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Your cart is empty"
            );
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<order_item> orderItems = new ArrayList<>();

        // Validate food and calculate total using current food prices.
        for (cart_item cartItem : cartItems) {

            if (cartItem.getQuantity() == null
                    || cartItem.getQuantity() <= 0) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid item quantity"
                );
            }

            food_item food = foodItemRepository
                .findById(cartItem.getFoodId())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A food item in your cart no longer exists"
                ));

            if (!Boolean.TRUE.equals(food.getIsAvailable())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    food.getFoodName() + " is currently unavailable"
                );
            }

            BigDecimal currentPrice = food.getPrice();

            if (currentPrice == null || currentPrice.signum() < 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid food price"
                );
            }

            BigDecimal itemTotal = currentPrice.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
            );

            totalAmount = totalAmount.add(itemTotal);

            order_item orderItem = new order_item();
            orderItem.setFoodId(food.getFoodId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(currentPrice);

            orderItems.add(orderItem);
        }

        // Create order.
        orders newOrder = new orders();

        newOrder.setCustomerId(customerId);
        newOrder.setDeliveryAddressId(address.getAddressId());
        newOrder.setTotalAmount(totalAmount);
        newOrder.setOrderStatus("PLACED");

        orders savedOrder = ordersRepository.save(newOrder);

        // Connect order items to the saved order.
        for (order_item orderItem : orderItems) {
            orderItem.setOrderId(savedOrder.getOrderId());
        }

        orderItemRepository.saveAll(orderItems);

        // Empty the customer's cart after successful order creation.
        cartItemRepository.deleteByCartId(customerCart.getCartId());

        return savedOrder;
    }

    // Customer views all their orders.
    @Transactional(readOnly = true)
    public List<orders> getCustomerOrders(Integer customerId) {

        return ordersRepository
            .findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    // Customer views a specific order.
    @Transactional(readOnly = true)
    public orders getCustomerOrder(
            Integer orderId,
            Integer customerId) {

        return ordersRepository
            .findByOrderIdAndCustomerId(orderId, customerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found"
            ));
    }

    // Customer views items belonging to their order.
    @Transactional(readOnly = true)
    public List<order_item> getCustomerOrderItems(
            Integer orderId,
            Integer customerId) {

        getCustomerOrder(orderId, customerId);

        return orderItemRepository.findByOrderId(orderId);
    }

    // Seller views only their own food orders.
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSellerOrders(Integer sellerId) {

        List<food_item> sellerFoods =
            foodItemRepository.findBySellerId(sellerId);

        if (sellerFoods.isEmpty()) {
            return List.of();
        }

        List<Integer> foodIds = new ArrayList<>();

        for (food_item food : sellerFoods) {
            if (food.getFoodId() != null) {
                foodIds.add(food.getFoodId());
            }
        }

        if (foodIds.isEmpty()) {
            return List.of();
        }

        List<order_item> orderItems =
            orderItemRepository.findByFoodIdIn(foodIds);

        List<Map<String, Object>> sellerOrders = new ArrayList<>();

        for (order_item item : orderItems) {

            food_item food = foodItemRepository
                .findById(item.getFoodId())
                .orElse(null);

            orders order = ordersRepository
                .findById(item.getOrderId())
                .orElse(null);

            if (food == null || order == null) {
                continue;
            }

            Map<String, Object> details = new LinkedHashMap<>();

            details.put("orderId", order.getOrderId());
            details.put("orderStatus", order.getOrderStatus());
            details.put("createdAt", order.getCreatedAt());

            details.put("foodId", food.getFoodId());
            details.put("foodName", food.getFoodName());
            details.put("quantity", item.getQuantity());
            details.put("price", item.getPrice());

            sellerOrders.add(details);
        }

        return sellerOrders;
    }
}
