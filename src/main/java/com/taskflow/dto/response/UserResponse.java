package com.taskflow.dto.response;
import com.taskflow.enums.UserRole;
import lombok.Builder; import lombok.Data;
import java.time.Instant;
@Data @Builder
public class UserResponse {
    private Long id;
    private String email, username, fullName;
    private UserRole role;
    private Instant createdAt;
}
