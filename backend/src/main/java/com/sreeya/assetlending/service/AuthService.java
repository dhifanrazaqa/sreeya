package com.sreeya.assetlending.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sreeya.assetlending.dto.LoginRequest;
import com.sreeya.assetlending.dto.LoginResponse;
import com.sreeya.assetlending.dto.UserProfileResponse;
import com.sreeya.assetlending.entity.User;
import com.sreeya.assetlending.exception.ResourceNotFoundException;
import com.sreeya.assetlending.repository.UserRepository;
import com.sreeya.assetlending.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new BadCredentialsException("Username atau password salah"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadCredentialsException("Username atau password salah");
        }

        String token = jwtService.generateToken(user);
        return new LoginResponse(token, toProfile(user));
    }

    public UserProfileResponse getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));
        return toProfile(user);
    }

    private UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }
}
