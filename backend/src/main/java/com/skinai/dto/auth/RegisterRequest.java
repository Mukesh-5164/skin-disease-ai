package com.skinai.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * RegisterRequest — Authentication DTO Layer
 *
 * Carries the registration form data from React to AuthController.
 * Every field is validated by Jakarta Validation before the request
 * reaches the service layer.
 *
 * Contract: API_CONTRACT.md § 4 — POST /api/v1/auth/register
 * Variables: VARIABLE_DICTIONARY.md § 2.1 — RegisterRequest fields
 * Decision:  ADR-010 — Registration does NOT issue JWT tokens
 *
 * password is an INPUT-ONLY field.
 * It must never appear in any response DTO, JSON body, or log line.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    /**
     * Full legal name of the user.
     * Maps to: users.full_name (VARCHAR 100)
     * JSON key: fullName
     */
    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String fullName;

    /**
     * Email address — used as the unique login identifier.
     * Maps to: users.email (VARCHAR 255, UNIQUE)
     * JSON key: email
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    /**
     * Raw plaintext password — INPUT ONLY.
     * BCrypt-hashed before persistence. Never returned. Never logged.
     * Maps to: users.password (stored as BCrypt hash)
     * JSON key: password
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    /**
     * Age of the user in years.
     * Used by Gemini as patientAge in recommendations.
     * Maps to: users.age (INTEGER)
     * JSON key: age
     */
    @NotNull(message = "Age is required")
    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 120, message = "Age must not exceed 120")
    private Integer age;

    /**
     * Gender of the user.
     * Used by Gemini as patientGender in recommendations.
     * Maps to: users.gender (VARCHAR 20)
     * JSON key: gender
     */
    @NotBlank(message = "Gender is required")
    @Size(max = 20, message = "Gender must not exceed 20 characters")
    private String gender;
}
