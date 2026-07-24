package com.skinai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skinai.dto.auth.LoginRequest;
import com.skinai.dto.auth.LoginResponse;
import com.skinai.dto.auth.RegisterRequest;
import com.skinai.dto.auth.RegisterResponse;
import com.skinai.exception.EmailAlreadyExistsException;
import com.skinai.exception.InvalidCredentialsException;
import com.skinai.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("POST /api/v1/auth/register should return 201 Created on valid input")
    void register_Success() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Jane Doe")
                .email("jane@example.com")
                .password("SecurePass123!")
                .age(28)
                .gender("Female")
                .build();

        UUID userId = UUID.randomUUID();
        RegisterResponse response = RegisterResponse.builder()
                .userId(userId)
                .fullName("Jane Doe")
                .email("jane@example.com")
                .message("User registered successfully.")
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("jane@example.com"))
                .andExpect(jsonPath("$.message").value("User registered successfully."));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should return 400 Bad Request on blank input")
    void register_InvalidInput_Returns400() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("") // Blank
                .email("invalid-email")
                .password("short")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return 200 OK with JWT token on valid credentials")
    void login_Success() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("jane@example.com")
                .password("SecurePass123!")
                .build();

        UUID userId = UUID.randomUUID();
        LoginResponse response = LoginResponse.builder()
                .accessToken("mock.jwt.token")
                .tokenType("Bearer")
                .expiresIn(900L)
                .userId(userId)
                .fullName("Jane Doe")
                .email("jane@example.com")
                .message("Login successful.")
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mock.jwt.token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.userId").value(userId.toString()));
    }
}
