package com.sreeya.assetlending.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sreeya.assetlending.dto.LoginRequest;
import com.sreeya.assetlending.dto.LoginResponse;
import com.sreeya.assetlending.dto.UserProfileResponse;
import com.sreeya.assetlending.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/profile")
    public UserProfileResponse profile(Authentication authentication) {
        return authService.getProfile(authentication.getName());
    }
}