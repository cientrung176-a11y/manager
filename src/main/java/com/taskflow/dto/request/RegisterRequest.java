package com.taskflow.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class RegisterRequest {
    @Email @NotBlank private String email;
    @NotBlank @Size(min=3,max=100) @Pattern(regexp="^[a-zA-Z0-9_-]+$") private String username;
    @NotBlank @Size(min=8,max=100)
    @Pattern(regexp="^(?=.*[A-Z])(?=.*\\d).+$", message="Cần ít nhất 1 chữ hoa và 1 số")
    private String password;
    @Size(max=200) private String fullName;
}
