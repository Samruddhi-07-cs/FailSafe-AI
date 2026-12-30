package com.failsafeai.dto;

import java.time.Instant;
import java.util.List;

import com.failsafeai.entity.RiskClassification;

public record RiskAssessmentResponse(
        Long applicationId,
        int score,
        RiskClassification classification,
        int deadlineRisk,
        int missingDocumentRisk,
        int dependencyRisk,
        int verificationDelayRisk,
        List<String> factors,
        Instant calculatedAt) {

}
