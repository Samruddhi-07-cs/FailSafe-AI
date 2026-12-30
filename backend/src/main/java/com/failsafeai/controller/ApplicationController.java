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

import com.failsafeai.dto.ApplicationResponse;
import com.failsafeai.dto.CreateApplicationRequest;
import com.failsafeai.dto.UpdateApplicationStatusRequest;
import com.failsafeai.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applications;

    public ApplicationController(ApplicationService applications) {
        this.applications = applications;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(Authentication authentication,
            @Valid @RequestBody CreateApplicationRequest request) {
        return applications.create(authentication.getName(), request);
    }

    @GetMapping
    public List<ApplicationResponse> list(Authentication authentication) {
        return applications.list(authentication.getName());
    }

    @GetMapping("/{applicationId}")
    public ApplicationResponse get(Authentication authentication, @PathVariable Long applicationId) {
        return applications.get(authentication.getName(), applicationId);
    }

    @PatchMapping("/{applicationId}/status")
    public ApplicationResponse updateStatus(Authentication authentication, @PathVariable Long applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {
        return applications.updateStatus(authentication.getName(), applicationId, request.status());
    }
}
