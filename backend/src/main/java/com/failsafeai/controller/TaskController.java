package com.failsafeai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.failsafeai.dto.CreateTaskRequest;
import com.failsafeai.dto.TaskResponse;
import com.failsafeai.dto.UpdateTaskStatusRequest;
import com.failsafeai.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService tasks;

    public TaskController(TaskService tasks) {
        this.tasks = tasks;
    }

    @PostMapping("/applications/{applicationId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(Authentication authentication, @PathVariable Long applicationId,
            @Valid @RequestBody CreateTaskRequest request) {
        return tasks.create(authentication.getName(), applicationId, request);
    }

    @GetMapping("/applications/{applicationId}/tasks")
    public List<TaskResponse> list(Authentication authentication, @PathVariable Long applicationId) {
        return tasks.list(authentication.getName(), applicationId);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public TaskResponse updateStatus(Authentication authentication, @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskStatusRequest request) {
        return tasks.updateStatus(authentication.getName(), taskId, request.status());
    }
}
