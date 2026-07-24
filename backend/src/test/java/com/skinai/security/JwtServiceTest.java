package com.skinai.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private final String testSecret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long testExpiration = 900000L; // 15 minutes

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", testSecret);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", testExpiration);
    }

    @Test
    @DisplayName("Should generate a valid non-null JWT token")
    void generateToken_Success() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken("user@example.com", userId);

        assertNotNull(token);
        assertFalse(token.trim().isEmpty());
    }

    @Test
    @DisplayName("Should extract correct email subject from generated token")
    void extractEmail_Success() {
        UUID userId = UUID.randomUUID();
        String email = "user@example.com";
        String token = jwtService.generateToken(email, userId);

        String extractedEmail = jwtService.extractEmail(token);
        assertEquals(email, extractedEmail);
    }

    @Test
    @DisplayName("Should extract correct userId claim from generated token")
    void extractUserId_Success() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken("user@example.com", userId);

        String extractedUserId = jwtService.extractUserId(token);
        assertEquals(userId.toString(), extractedUserId);
    }

    @Test
    @DisplayName("Should validate token successfully for matching email")
    void isTokenValid_Success() {
        UUID userId = UUID.randomUUID();
        String email = "user@example.com";
        String token = jwtService.generateToken(email, userId);

        assertTrue(jwtService.isTokenValid(token, email));
        assertFalse(jwtService.isTokenValid(token, "other@example.com"));
    }
}
