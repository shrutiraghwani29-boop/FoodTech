
package com.homefoodmaker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.payment;

public interface PaymentRepository extends JpaRepository<payment, Integer> {

    Optional<payment> findByOrderId(Integer orderId);
}
