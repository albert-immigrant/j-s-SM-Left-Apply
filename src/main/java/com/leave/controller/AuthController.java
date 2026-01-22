package com.leave.controller;

import com.leave.dto.AuthResponse;
import com.leave.dto.LoginRequest;
import com.leave.dto.RegisterRequest;
import com.leave.dto.TenantRegisterRequest;
import com.leave.dto.TenantResponse;
import com.leave.service.AuthService;
import com.leave.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TenantService tenantService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tenant")
    public ResponseEntity<TenantResponse> registerTenant(@Valid @RequestBody TenantRegisterRequest request) {
        TenantResponse response = tenantService.registerTenant(request);
        return ResponseEntity.status(201).body(response);
    }
}
