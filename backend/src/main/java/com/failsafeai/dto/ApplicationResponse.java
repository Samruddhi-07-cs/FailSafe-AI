package com.failsafeai.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.failsafeai.entity.ApplicationStatus;
import com.failsafeai.entity.ApplicationType;

public record ApplicationResponse(Long id, Long ownerId, ApplicationType type, String title,
        LocalDate deadline, ApplicationStatus status, Instant createdAt, Instant updatedAt) {

}
