package com.failsafeai.dto;

import java.time.LocalDate;

import com.failsafeai.entity.ApplicationType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateApplicationRequest(
        @NotNull
        ApplicationType type,
        @NotBlank
        @Size(max = 180)
        String title,
        @NotNull
        @FutureOrPresent
        LocalDate deadline) {

}
