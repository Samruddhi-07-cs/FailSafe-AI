package com.failsafeai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.TaskEntity;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findAllByApplicationIdOrderByDueDateAsc(Long applicationId);

    Optional<TaskEntity> findByIdAndApplicationId(Long id, Long applicationId);
}
