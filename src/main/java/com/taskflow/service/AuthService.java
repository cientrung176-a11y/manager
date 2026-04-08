package com.taskflow.service;
import com.taskflow.dto.request.*; import com.taskflow.dto.response.AuthResponse;
public interface AuthService {
    AuthResponse register(RegisterRequest req);
    AuthResponse login(LoginRequest req);
}
