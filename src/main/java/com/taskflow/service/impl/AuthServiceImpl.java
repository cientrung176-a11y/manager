package com.taskflow.service.impl;
import com.taskflow.dto.request.*;
import com.taskflow.dto.response.*;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtService;
import com.taskflow.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) throw AppException.conflict("Email đã tồn tại");
        if (userRepository.existsByUsername(req.getUsername())) throw AppException.conflict("Username đã tồn tại");
        User user = User.builder().email(req.getEmail()).username(req.getUsername())
            .passwordHash(passwordEncoder.encode(req.getPassword())).fullName(req.getFullName()).build();
        return toResponse(userRepository.save(user)); }

    @Override @Transactional(readOnly=true)
    public AuthResponse login(LoginRequest req) {
        try { authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())); }
        catch (BadCredentialsException e) { throw AppException.badRequest("Email hoặc mật khẩu không đúng"); }
        User user = userRepository.findByEmail(req.getEmail()).orElseThrow();
        return toResponse(user); }

    private AuthResponse toResponse(User u) {
        return AuthResponse.builder()
            .accessToken(jwtService.generateAccessToken(u.getEmail()))
            .refreshToken(jwtService.generateRefreshToken(u.getEmail()))
            .tokenType("Bearer")
            .user(UserResponse.builder().id(u.getId()).email(u.getEmail()).username(u.getUsername())
                .fullName(u.getFullName()).role(u.getRole()).createdAt(u.getCreatedAt()).build())
            .build(); }
}
