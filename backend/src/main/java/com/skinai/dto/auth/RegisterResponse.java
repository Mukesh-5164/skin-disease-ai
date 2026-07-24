package com.skinai.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * RegisterResponse — Authentication DTO Layer
 *
 * Returned by POST /api/v1/auth/register on successful user creation.
 * Contains only identity confirmation fields — NO authentication tokens.
 *
 * Contract: API_CONTRACT.md § 4 — POST /api/v1/auth/register (201 Created)
 * Variables: VARIABLE_DICTIONARY.md § 2.2 — RegisterResponse fields
 * Decision:  ADR-010 — Registration is separate from authentication
 *
 * MUST NOT contain: password, accessToken, refreshToken, tokenType,
 *                   expiresIn, createdAt, updatedAt
 *
 * After registration, React redirects the user to the login page.
 * JWT tokens are issued exclusively by POST /api/v1/auth/login.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterResponse {

    /**
     * UUID of the newly created user.
     * Maps to: users.user_id
     * JSON key: userId
     */
    private UUID userId;

    /**
     * Full name of the registered user — confirmation back to the client.
     * Maps to: users.full_name
     * JSON key: fullName
     */
    private String fullName;

    /**
     * Email of the registered user — confirmation back to the client.
     * Maps to: users.email
     * JSON key: email
     */
    private String email;

    /**
     * Human-readable confirmation message.
     * Example: "Registration successful. Please log in."
     * JSON key: message
     */
    private String message;
}
