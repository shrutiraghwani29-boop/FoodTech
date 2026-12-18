
package com.homefoodmaker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.cart;

public interface CartRepository extends JpaRepository<cart, Integer> {

    Optional<cart> findByCustomerId(Integer customerId);
}
