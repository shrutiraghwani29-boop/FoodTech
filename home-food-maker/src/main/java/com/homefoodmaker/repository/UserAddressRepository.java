package com.homefoodmaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.user_address;

public interface UserAddressRepository extends JpaRepository<user_address, Integer> {

    List<user_address> findByUserId(Integer userId);

    Optional<user_address> findByAddressIdAndUserId(
            Integer addressId,
            Integer userId
    );
}