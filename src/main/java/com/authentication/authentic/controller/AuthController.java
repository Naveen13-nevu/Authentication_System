package com.authentication.authentic.controller;

import com.authentication.authentic.io.*;
import com.authentication.authentic.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody ProfileRequest request) {
        return authService.register(request);
    }

    @PostMapping("/verify")
    public String verify(@RequestBody OtpRequest request) {
        return authService.verifyOtp(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}