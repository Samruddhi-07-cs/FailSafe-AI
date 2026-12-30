package com.failsafeai.dto;

import com.failsafeai.entity.DocumentVerificationStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateDocumentVerificationRequest(@NotNull
        DocumentVerificationStatus status) {

}
