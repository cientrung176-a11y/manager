package com.taskflow.service;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.entity.User;
import com.taskflow.exception.AppException;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtService;
import com.taskflow.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuthenticationManager authenticationManager;
    @InjectMocks AuthServiceImpl authService;

    @Test @DisplayName("Đăng ký thành công")
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("test@test.com"); req.setUsername("user"); req.setPassword("Pass1234");
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByUsername(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(userRepository.save(any())).thenAnswer(i -> {
            User u = i.getArgument(0);
            return User.builder().id(1L).email(u.getEmail()).username(u.getUsername())
                .passwordHash(u.getPasswordHash()).build(); });
        when(jwtService.generateAccessToken(any())).thenReturn("access");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh");
        var result = authService.register(req);
        assertThat(result.getAccessToken()).isEqualTo("access");
        assertThat(result.getUser().getEmail()).isEqualTo("test@test.com"); }

    @Test @DisplayName("Email trùng → 409 Conflict")
    void register_duplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("dup@test.com"); req.setUsername("u"); req.setPassword("P1");
        when(userRepository.existsByEmail("dup@test.com")).thenReturn(true);
        assertThatThrownBy(() -> authService.register(req)).isInstanceOf(AppException.class); }
}
