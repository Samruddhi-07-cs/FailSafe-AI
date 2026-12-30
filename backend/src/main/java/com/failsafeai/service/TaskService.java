package com.failsafeai.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.dto.CreateTaskRequest;
import com.failsafeai.dto.TaskResponse;
import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.entity.TaskStatus;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;
import com.failsafeai.exception.ConflictException;
import com.failsafeai.exception.ResourceNotFoundException;
import com.failsafeai.repository.TaskDependencyRepository;
import com.failsafeai.repository.TaskRepository;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository tasks;
    private final TaskDependencyRepository dependencies;
    private final ApplicationService applications;
    private final UserService users;

    public TaskService(TaskRepository tasks, TaskDependencyRepository dependencies,
            ApplicationService applications, UserService users) {
        this.tasks = tasks;
        this.dependencies = dependencies;
        this.applications = applications;
        this.users = users;
    }

    @Transactional
    public TaskResponse create(String email, Long applicationId, CreateTaskRequest request) {
        ApplicationEntity application = applications.requireReadable(email, applicationId);
        if (!application.getOwner().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Only the application owner can add tasks");
        }
        return toResponse(tasks.save(new TaskEntity(application, request.title().trim(),
                request.description(), request.dueDate())));
    }

    public List<TaskResponse> list(String email, Long applicationId) {
        applications.requireReadable(email, applicationId);
        return tasks.findAllByApplicationIdOrderByDueDateAsc(applicationId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TaskResponse updateStatus(String email, Long taskId, TaskStatus status) {
        TaskEntity task = tasks.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        ApplicationEntity application = applications.requireReadable(email, task.getApplication().getId());
        UserEntity user = users.requireByEmail(email);
        if (user.getRole() != UserRole.OFFICER && !application.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this task");
        }
        if (status == TaskStatus.COMPLETED && dependencies.findAllByDependentTask_Id(taskId).stream()
                .anyMatch(dependency -> dependency.getPrerequisiteTask().getStatus() != TaskStatus.COMPLETED)) {
            throw new ConflictException("Complete all prerequisite tasks before completing this task");
        }
        task.updateStatus(status);
        return toResponse(task);
    }

    public TaskResponse toResponse(TaskEntity task) {
        return new TaskResponse(task.getId(), task.getApplication().getId(), task.getTitle(),
                task.getDescription(), task.getDueDate(), task.getStatus(), task.getCreatedAt(), task.getUpdatedAt());
    }
}
