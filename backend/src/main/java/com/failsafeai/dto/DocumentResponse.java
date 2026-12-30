package com.failsafeai.dto;

import java.time.Instant;

import com.failsafeai.entity.DocumentVerificationStatus;

public record DocumentResponse(Long id, Long applicationId, String documentType, String fileName,
        String contentType, boolean required, DocumentVerificationStatus verificationStatus,
        Instant createdAt, Instant updatedAt) {

}
