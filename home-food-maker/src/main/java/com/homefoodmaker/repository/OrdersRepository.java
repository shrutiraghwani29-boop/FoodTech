
package com.homefoodmaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.orders;

public interface OrdersRepository extends JpaRepository<orders, Integer> {

    List<orders> findByCustomerIdOrderByCreatedAtDesc(Integer customerId);

    Optional<orders> findByOrderIdAndCustomerId(Integer orderId, Integer customerId);
}
