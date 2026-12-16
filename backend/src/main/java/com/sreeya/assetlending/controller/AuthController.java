package com.sreeya.assetlending.controller;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sreeya.assetlending.dto.LoginRequest;
import com.sreeya.assetlending.dto.LoginResponse;
import com.sreeya.assetlending.dto.UserProfileResponse;
import com.sreeya.assetlending.security.JwtAuthFilter;
import com.sreeya.assetlending.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final long expirationMs;
    private final boolean cookieSecure;

    public AuthController(
            AuthService authService,
            @Value("${app.jwt.expiration-ms}") long expirationMs,
            @Value("${app.cookie.secure:false}") boolean cookieSecure
    ) {
        this.authService = authService;
        this.expirationMs = expirationMs;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/login")
    public ResponseEntity<UserProfileResponse> login(@Valid @RequestBody LoginRequest req) {
        LoginResponse result = authService.login(req);

        ResponseCookie cookie = ResponseCookie.from(JwtAuthFilter.ACCESS_TOKEN_COOKIE, result.token())
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(expirationMs))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(result.user());
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        ResponseCookie expiredCookie = ResponseCookie.from(JwtAuthFilter.ACCESS_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie.toString())
                .body(Map.of("message", "Berhasil logout"));
    }

    @GetMapping("/profile")
    public UserProfileResponse profile(Authentication authentication) {
        return authService.getProfile(authentication.getName());
    }
}
