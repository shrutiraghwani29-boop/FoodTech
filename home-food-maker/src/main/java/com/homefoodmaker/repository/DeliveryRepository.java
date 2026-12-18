
package com.homefoodmaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.delivery;

public interface DeliveryRepository extends JpaRepository<delivery, Integer> {

    List<delivery> findByDeliveryBoyId(Integer deliveryBoyId);

    Optional<delivery> findByOrderId(Integer orderId);
}
