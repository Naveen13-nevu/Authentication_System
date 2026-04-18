package com.authentication.authentic.io;

import lombok.Data;

@Data
public class OtpRequest {
    private String email;
    private String otp;
}