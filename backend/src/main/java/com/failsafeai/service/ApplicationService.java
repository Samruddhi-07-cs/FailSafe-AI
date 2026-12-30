package com.failsafeai.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.dto.ApplicationResponse;
import com.failsafeai.dto.CreateApplicationRequest;
import com.failsafeai.entity.ApplicationStatus;
import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;
import com.failsafeai.exception.ConflictException;
import com.failsafeai.exception.ResourceNotFoundException;
import com.failsafeai.repository.ApplicationRepository;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private final ApplicationRepository applications;
    private final UserService users;

    public ApplicationService(ApplicationRepository applications, UserService users) {
        this.applications = applications;
        this.users = users;
    }

    @Transactional
    public ApplicationResponse create(String email, CreateApplicationRequest request) {
        UserEntity owner = users.requireByEmail(email);
        if (owner.getRole() != UserRole.STUDENT) {
            throw new AccessDeniedException("Only students can create applications");
        }
        return toResponse(applications.save(new ApplicationEntity(
                owner, request.type(), request.title().trim(), request.deadline())));
    }

    public List<ApplicationResponse> list(String email) {
        UserEntity user = users.requireByEmail(email);
        List<ApplicationEntity> result = user.getRole() == UserRole.OFFICER
                ? applications.findAll()
                : applications.findAllByOwnerIdOrderByDeadlineAsc(user.getId());
        return result.stream().map(this::toResponse).toList();
    }

    public ApplicationResponse get(String email, Long applicationId) {
        return toResponse(requireReadable(email, applicationId));
    }

    @Transactional
    public ApplicationResponse updateStatus(String email, Long applicationId, ApplicationStatus status) {
        ApplicationEntity application = requireReadable(email, applicationId);
        UserEntity user = users.requireByEmail(email);
        if (user.getRole() == UserRole.STUDENT) {
            if (status != ApplicationStatus.SUBMITTED && status != ApplicationStatus.WITHDRAWN) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Students cannot assign review outcomes");
            }
            boolean allowed = application.getStatus() == status
                    || (application.getStatus() == ApplicationStatus.DRAFT && status == ApplicationStatus.SUBMITTED)
                    || ((application.getStatus() == ApplicationStatus.SUBMITTED
                    || application.getStatus() == ApplicationStatus.UNDER_REVIEW)
                    && status == ApplicationStatus.WITHDRAWN);
            if (!allowed) {
                throw new ConflictException("Invalid application status transition");
            }
        }
        application.updateStatus(status);
        return toResponse(application);
    }

    public ApplicationEntity requireReadable(String email, Long applicationId) {
        UserEntity user = users.requireByEmail(email);
        ApplicationEntity application = applications.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
        if (user.getRole() != UserRole.OFFICER && !application.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this application");
        }
        return application;
    }

    public ApplicationResponse toResponse(ApplicationEntity application) {
        return new ApplicationResponse(application.getId(), application.getOwner().getId(),
                application.getType(), application.getTitle(), application.getDeadline(),
                application.getStatus(), application.getCreatedAt(), application.getUpdatedAt());
    }
}
