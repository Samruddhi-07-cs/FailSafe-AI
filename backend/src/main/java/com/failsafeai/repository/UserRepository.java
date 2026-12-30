package com.failsafeai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
