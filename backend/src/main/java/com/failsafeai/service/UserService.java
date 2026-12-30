package com.failsafeai.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.failsafeai.dto.CreateUserRequest;
import com.failsafeai.dto.UserResponse;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;
import com.failsafeai.exception.ConflictException;
import com.failsafeai.exception.ResourceNotFoundException;
import com.failsafeai.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(CreateUserRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ConflictException("Password must not exceed 72 UTF-8 bytes");
        }
        UserEntity user = users.save(new UserEntity(
                request.fullName().trim(), email, passwordEncoder.encode(request.password()), UserRole.STUDENT));
        return toResponse(user);
    }

    public UserEntity requireByEmail(String email) {
        return users.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    public UserResponse getCurrentUser(String email) {
        return toResponse(requireByEmail(email));
    }

    public UserResponse toResponse(UserEntity user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(),
                user.getCreatedAt(), user.getUpdatedAt());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
