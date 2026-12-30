package com.failsafeai.dto;

import com.failsafeai.entity.TaskStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(@NotNull
        TaskStatus status) {

}
