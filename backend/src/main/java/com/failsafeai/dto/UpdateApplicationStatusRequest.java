package com.failsafeai.dto;

import com.failsafeai.entity.ApplicationStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateApplicationStatusRequest(@NotNull
        ApplicationStatus status) {

}
