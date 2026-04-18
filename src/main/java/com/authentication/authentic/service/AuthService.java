package com.authentication.authentic.service;

import com.authentication.authentic.entity.UserEntity;
import com.authentication.authentic.io.*;
import com.authentication.authentic.repository.UserRepository;
import com.authentication.authentic.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public String register(ProfileRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        UserEntity user = UserEntity.builder()
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .isAccountVerified(false)
                .verifyOtp(generateOtp())
                .verifyOtpExpireAt(System.currentTimeMillis() + 5 * 60 * 1000)
                .build();

        userRepository.save(user);

        return "OTP generated";
    }

    public String verifyOtp(OtpRequest request) {

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getVerifyOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getVerifyOtpExpireAt() < System.currentTimeMillis()) {
            throw new RuntimeException("OTP expired");
        }

        user.setIsAccountVerified(true);
        user.setVerifyOtp(null);
        userRepository.save(user);

        return "Account verified";
    }

    public AuthResponse login(LoginRequest request) {

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        if (!user.getIsAccountVerified()) {
            throw new RuntimeException("Account not verified");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token, "Login successful");
    }

    private String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }
}