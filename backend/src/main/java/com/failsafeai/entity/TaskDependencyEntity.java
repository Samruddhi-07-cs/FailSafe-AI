package com.failsafeai.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "task_dependencies",
        uniqueConstraints = @UniqueConstraint(name = "uk_task_dependency_pair",
                columnNames = {"prerequisite_task_id", "dependent_task_id"}),
        indexes = {
            @Index(name = "idx_dependencies_prerequisite", columnList = "prerequisite_task_id"),
            @Index(name = "idx_dependencies_dependent", columnList = "dependent_task_id")
        })
public class TaskDependencyEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prerequisite_task_id", nullable = false)
    private TaskEntity prerequisiteTask;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dependent_task_id", nullable = false)
    private TaskEntity dependentTask;

    protected TaskDependencyEntity() {
    }

    public TaskDependencyEntity(TaskEntity prerequisiteTask, TaskEntity dependentTask) {
        this.prerequisiteTask = prerequisiteTask;
        this.dependentTask = dependentTask;
    }

    public TaskEntity getPrerequisiteTask() {
        return prerequisiteTask;
    }

    public TaskEntity getDependentTask() {
        return dependentTask;
    }
}
