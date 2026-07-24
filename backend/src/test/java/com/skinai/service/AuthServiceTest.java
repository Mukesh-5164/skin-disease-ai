package com.skinai.service;

import com.skinai.dto.auth.LoginRequest;
import com.skinai.dto.auth.LoginResponse;
import com.skinai.dto.auth.RegisterRequest;
import com.skinai.dto.auth.RegisterResponse;
import com.skinai.entity.User;
import com.skinai.exception.EmailAlreadyExistsException;
import com.skinai.exception.InvalidCredentialsException;
import com.skinai.mapper.UserMapper;
import com.skinai.repository.UserRepository;
import com.skinai.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        registerRequest = RegisterRequest.builder()
                .fullName("Jane Doe")
                .email("jane@example.com")
                .password("SecurePass123!")
                .age(28)
                .gender("Female")
                .build();

        loginRequest = LoginRequest.builder()
                .email("jane@example.com")
                .password("SecurePass123!")
                .build();

        user = User.builder()
                .userId(userId)
                .fullName("Jane Doe")
                .email("jane@example.com")
                .password("encoded_password_hash")
                .age(28)
                .gender("Female")
                .build();
    }

    @Test
    @DisplayName("Should successfully register a new user")
    void register_Success() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(userMapper.toEntity(registerRequest)).thenReturn(user);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encoded_password_hash");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toRegisterResponse(user)).thenReturn(
                RegisterResponse.builder()
                        .userId(userId)
                        .fullName("Jane Doe")
                        .email("jane@example.com")
                        .message("User registered successfully.")
                        .build()
        );

        RegisterResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals(userId, response.getUserId());
        assertEquals("jane@example.com", response.getEmail());
        assertEquals("User registered successfully.", response.getMessage());

        verify(userRepository).existsByEmail(registerRequest.getEmail());
        verify(passwordEncoder).encode("SecurePass123!");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Should throw EmailAlreadyExistsException when registering duplicate email")
    void register_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(registerRequest));

        verify(userRepository).existsByEmail(registerRequest.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should successfully authenticate and return JWT token on login")
    void login_Success() {
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())).thenReturn(true);
        when(jwtService.generateToken(user.getEmail(), user.getUserId())).thenReturn("mock_jwt_token");
        when(jwtService.getExpirationInSeconds()).thenReturn(900L);

        LoginResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("mock_jwt_token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(900L, response.getExpiresIn());
        assertEquals(userId, response.getUserId());

        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder).matches("SecurePass123!", "encoded_password_hash");
        verify(jwtService).generateToken(user.getEmail(), user.getUserId());
    }

    @Test
    @DisplayName("Should throw InvalidCredentialsException when email is not found")
    void login_UserNotFound_ThrowsException() {
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest));

        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    @DisplayName("Should throw InvalidCredentialsException when password does not match")
    void login_InvalidPassword_ThrowsException() {
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest));

        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder).matches("SecurePass123!", "encoded_password_hash");
    }
}
