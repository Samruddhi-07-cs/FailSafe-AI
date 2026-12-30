package com.failsafeai.dto;

import java.time.LocalDate;

public record SimulationResponse(
        int baselineScore,
        int projectedScore,
        int scoreChange,
        LocalDate baselineCompletion,
        LocalDate projectedCompletion,
        int verificationDelayDays,
        int taskDurationOverrideCount) {

}
