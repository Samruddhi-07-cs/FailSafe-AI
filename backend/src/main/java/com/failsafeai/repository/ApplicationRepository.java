package com.failsafeai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.ApplicationEntity;

public interface ApplicationRepository extends JpaRepository<ApplicationEntity, Long> {

    List<ApplicationEntity> findAllByOwnerIdOrderByDeadlineAsc(Long ownerId);

    Optional<ApplicationEntity> findByIdAndOwnerId(Long id, Long ownerId);
}
