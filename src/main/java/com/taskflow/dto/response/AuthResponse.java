package com.taskflow.dto.response;
import lombok.Builder; import lombok.Data;
@Data @Builder
public class AuthResponse {
    private String accessToken, refreshToken, tokenType;
    private UserResponse user;
}
