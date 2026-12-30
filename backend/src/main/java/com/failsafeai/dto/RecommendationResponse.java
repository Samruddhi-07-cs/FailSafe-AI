package com.failsafeai.dto;

import java.time.Instant;

public record RecommendationResponse(Long id, String priority, String title, String explanation,
        Instant createdAt) {

}
