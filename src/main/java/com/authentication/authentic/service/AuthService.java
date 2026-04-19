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
    private final EmailService emailService;


    public String register(ProfileRequest request) {

        String email = request.getEmail().trim().toLowerCase();


        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }


        String otp = generateOtp();

        UserEntity user = UserEntity.builder()
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .email(email)
                .password(request.getPassword())
                .isAccountVerified(false)
                .verifyOtp(otp)
                .verifyOtpExpireAt(System.currentTimeMillis() + 5 * 60 * 1000)
                .build();

        userRepository.save(user);


        emailService.sendOtpEmail(email, otp);

        return "OTP sent to email";
    }


    public String verifyOtp(OtpRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String otp = request.getOtp().trim();

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));


        System.out.println("DB OTP: " + user.getVerifyOtp());
        System.out.println("Entered OTP: " + otp);

        if (!user.getVerifyOtp().equals(otp)) {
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

        String email = request.getEmail().trim().toLowerCase();

        UserEntity user = userRepository.findByEmail(email)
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