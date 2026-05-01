package com.finflow.user.service;

import com.finflow.user.dto.request.LoginRequest;
import com.finflow.user.dto.request.RefreshTokenRequest;
import com.finflow.user.dto.request.RegisterRequest;
import com.finflow.user.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
    void logout(String accessToken, String refreshToken);
    void sendOtp(String email);
    AuthResponse verifyEmail(String email, String otp);
    void forgotPassword(String email);
    void resetPassword(String token, String newPassword);
}
