package com.failsafeai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.failsafeai.dto.AuthResponse;
import com.failsafeai.dto.CreateUserRequest;
import com.failsafeai.dto.LoginRequest;
import com.failsafeai.dto.UserResponse;
import com.failsafeai.service.AuthenticationService;
import com.failsafeai.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService users;
    private final AuthenticationService authentication;

    public UserController(UserService users, AuthenticationService authentication) {
        this.users = users;
        this.authentication = authentication;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody CreateUserRequest request) {
        return users.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authentication.login(request);
    }

    @GetMapping("/me")
    public UserResponse currentUser(Authentication authentication) {
        return users.getCurrentUser(authentication.getName());
    }
}
