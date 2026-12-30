package com.failsafeai.service;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.dto.CreateTaskDependencyRequest;
import com.failsafeai.dto.TaskDependencyResponse;
import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.exception.ConflictException;
import com.failsafeai.exception.ResourceNotFoundException;
import com.failsafeai.repository.TaskDependencyRepository;
import com.failsafeai.repository.TaskRepository;

@Service
@Transactional(readOnly = true)
public class TaskDependencyService {

    private final TaskDependencyRepository dependencies;
    private final TaskRepository tasks;
    private final ApplicationService applications;

    public TaskDependencyService(TaskDependencyRepository dependencies, TaskRepository tasks,
            ApplicationService applications) {
        this.dependencies = dependencies;
        this.tasks = tasks;
        this.applications = applications;
    }

    @Transactional
    public TaskDependencyResponse create(String email, Long applicationId, CreateTaskDependencyRequest request) {
        ApplicationEntity application = applications.requireReadable(email, applicationId);
        TaskEntity prerequisite = tasks.findById(request.prerequisiteTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", request.prerequisiteTaskId()));
        TaskEntity dependent = tasks.findById(request.dependentTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", request.dependentTaskId()));

        if (!prerequisite.getApplication().getId().equals(applicationId)
                || !dependent.getApplication().getId().equals(applicationId)) {
            throw new ConflictException("Both tasks must belong to the requested application");
        }
        if (prerequisite.getId().equals(dependent.getId())) {
            throw new ConflictException("A task cannot depend on itself");
        }
        if (dependencies.existsByPrerequisiteTask_IdAndDependentTask_Id(prerequisite.getId(), dependent.getId())) {
            throw new ConflictException("This task dependency already exists");
        }

        List<TaskDependencyEntity> applicationEdges = dependencies
                .findAllByDependentTask_Application_Id(application.getId());
        if (wouldCreateCycle(applicationEdges, dependent.getId(), prerequisite.getId())) {
            throw new ConflictException("This dependency would create a circular workflow");
        }

        return toResponse(dependencies.save(new TaskDependencyEntity(prerequisite, dependent)));
    }

    public List<TaskDependencyResponse> list(String email, Long applicationId) {
        applications.requireReadable(email, applicationId);
        return dependencies.findAllByDependentTask_Application_Id(applicationId)
                .stream().map(this::toResponse).toList();
    }

    private boolean wouldCreateCycle(List<TaskDependencyEntity> edges, Long start, Long target) {
        Map<Long, List<Long>> downstream = new HashMap<>();
        for (TaskDependencyEntity edge : edges) {
            downstream.computeIfAbsent(edge.getPrerequisiteTask().getId(), ignored -> new java.util.ArrayList<>())
                    .add(edge.getDependentTask().getId());
        }

        ArrayDeque<Long> queue = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            Long current = queue.removeFirst();
            if (current.equals(target)) {
                return true;
            }
            if (visited.add(current)) {
                queue.addAll(downstream.getOrDefault(current, List.of()));
            }
        }
        return false;
    }

    private TaskDependencyResponse toResponse(TaskDependencyEntity dependency) {
        return new TaskDependencyResponse(dependency.getId(), dependency.getPrerequisiteTask().getId(),
                dependency.getDependentTask().getId(), dependency.getCreatedAt());
    }
}
