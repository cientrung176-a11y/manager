package com.taskflow.controller;
import com.taskflow.dto.request.*;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth") @RequiredArgsConstructor @Tag(name="Auth")
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register") @Operation(summary="Đăng ký")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(201).body(authService.register(req)); }
    @PostMapping("/login") @Operation(summary="Đăng nhập")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req)); }
}
