package com.failsafeai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.failsafeai.dto.CreateTaskDependencyRequest;
import com.failsafeai.dto.TaskDependencyResponse;
import com.failsafeai.service.TaskDependencyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications/{applicationId}/dependencies")
public class TaskDependencyController {

    private final TaskDependencyService dependencies;

    public TaskDependencyController(TaskDependencyService dependencies) {
        this.dependencies = dependencies;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDependencyResponse create(Authentication authentication, @PathVariable Long applicationId,
            @Valid @RequestBody CreateTaskDependencyRequest request) {
        return dependencies.create(authentication.getName(), applicationId, request);
    }

    @GetMapping
    public List<TaskDependencyResponse> list(Authentication authentication, @PathVariable Long applicationId) {
        return dependencies.list(authentication.getName(), applicationId);
    }
}
