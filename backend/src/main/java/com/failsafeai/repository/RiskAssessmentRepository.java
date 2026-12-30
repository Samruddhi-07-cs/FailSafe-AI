package com.failsafeai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.RiskAssessmentEntity;

public interface RiskAssessmentRepository extends JpaRepository<RiskAssessmentEntity, Long> {

    Optional<RiskAssessmentEntity> findTopByApplication_IdOrderByCreatedAtDesc(Long applicationId);
}
