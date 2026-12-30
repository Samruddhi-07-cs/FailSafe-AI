package com.failsafeai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.SimulationEntity;

public interface SimulationRepository extends JpaRepository<SimulationEntity, Long> {

    List<SimulationEntity> findAllByApplication_IdOrderByCreatedAtDesc(Long applicationId);
}
