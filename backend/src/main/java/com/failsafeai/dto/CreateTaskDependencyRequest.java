package com.failsafeai.dto;

import jakarta.validation.constraints.NotNull;

public record CreateTaskDependencyRequest(
        @NotNull
        Long prerequisiteTaskId,
        @NotNull
        Long dependentTaskId) {

}
