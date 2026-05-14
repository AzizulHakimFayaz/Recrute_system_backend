package com.smartrecrute.system.controller;

import com.smartrecrute.system.dto.request.LoginRequest;
import com.smartrecrute.system.dto.request.RegisterRequest;
import com.smartrecrute.system.dto.response.ApiResponse;
import com.smartrecrute.system.dto.response.AuthResponse;
import com.smartrecrute.system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register — Public endpoint to create a new user account.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse authResponse = authService.register(request);
        return ResponseEntity.ok(
                ApiResponse.success("User registered successfully", authResponse)
        );
    }

    /**
     * POST /api/auth/login — Public endpoint to authenticate an existing user.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(
                ApiResponse.success("Login successful", authResponse)
        );
    }
}
