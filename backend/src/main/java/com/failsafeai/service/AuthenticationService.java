package com.failsafeai.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.failsafeai.dto.AuthResponse;
import com.failsafeai.dto.LoginRequest;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.security.JwtTokenService;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserService users;
    private final JwtTokenService tokens;

    public AuthenticationService(AuthenticationManager authenticationManager, UserService users,
            JwtTokenService tokens) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.tokens = tokens;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                request.email().trim(), request.password()));
        UserEntity user = users.requireByEmail(request.email());
        return new AuthResponse(tokens.issue(user), "Bearer", tokens.getExpirationSeconds(), users.toResponse(user));
    }
}
