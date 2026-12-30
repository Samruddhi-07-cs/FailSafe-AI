package com.failsafeai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.RecommendationEntity;

public interface RecommendationRepository extends JpaRepository<RecommendationEntity, Long> {

    List<RecommendationEntity> findAllByApplication_IdAndResolvedFalseOrderByCreatedAtDesc(Long applicationId);

    void deleteAllByApplication_Id(Long applicationId);
}
