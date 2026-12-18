package com.homefoodmaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homefoodmaker.entity.user;

public interface UserRepository extends JpaRepository<user, Integer> {

    Optional<user> findByEmail(String email);

    boolean existsByEmail(String email);

    List<user> findByRole(String role);

    List<user> findByRoleAndApprovalStatus(
        String role,
        String approvalStatus
    );
}