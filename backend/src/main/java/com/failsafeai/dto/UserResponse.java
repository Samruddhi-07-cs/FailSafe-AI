package com.failsafeai.dto;

import java.time.Instant;

import com.failsafeai.entity.UserRole;

public record UserResponse(Long id, String fullName, String email, UserRole role,
        Instant createdAt, Instant updatedAt) {

}
