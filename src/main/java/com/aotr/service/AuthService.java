package com.aotr.service;

import com.aotr.dto.request.LoginRequest;
import com.aotr.dto.request.RefreshRequest;
import com.aotr.dto.request.RegisterRequest;
import com.aotr.dto.response.AuthResponse;
import com.aotr.dto.response.SessionResponse;

import java.util.Optional;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshRequest request);
    void logout(String refreshToken);
    Optional<SessionResponse> getSession(String userId);
}
