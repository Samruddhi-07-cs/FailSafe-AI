package com.failsafeai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.DocumentEntity;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    List<DocumentEntity> findAllByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}
