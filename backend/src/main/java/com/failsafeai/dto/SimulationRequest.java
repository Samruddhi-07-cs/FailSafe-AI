package com.failsafeai.dto;

import java.util.Map;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SimulationRequest(
        @NotNull
        Map<Long, @Min(1) @Max(30) Integer> taskDurationDays,
        @Min(0)
        @Max(90)
        int verificationDelayDays) {

}
