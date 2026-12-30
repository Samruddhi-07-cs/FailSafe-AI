package com.failsafeai.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank
        @Size(max = 180)
        String title,
        @Size(max = 2000)
        String description,
        LocalDate dueDate) {

}
