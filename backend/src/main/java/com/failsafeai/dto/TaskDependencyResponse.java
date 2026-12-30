package com.failsafeai.dto;

import java.time.Instant;

public record TaskDependencyResponse(Long id, Long prerequisiteTaskId, Long dependentTaskId,
        Instant createdAt) {

}
