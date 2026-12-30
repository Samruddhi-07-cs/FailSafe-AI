package com.failsafeai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.failsafeai.entity.TaskDependencyEntity;

public interface TaskDependencyRepository extends JpaRepository<TaskDependencyEntity, Long> {

    List<TaskDependencyEntity> findAllByDependentTask_Application_Id(Long applicationId);

    List<TaskDependencyEntity> findAllByDependentTask_Id(Long dependentTaskId);

    boolean existsByPrerequisiteTask_IdAndDependentTask_Id(Long prerequisiteTaskId, Long dependentTaskId);
}
