package com.failsafeai.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.failsafeai.entity.TaskStatus;

public record TaskResponse(Long id, Long applicationId, String title, String description,
        LocalDate dueDate, TaskStatus status, Instant createdAt, Instant updatedAt) {

}
