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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skinai.security.JwtService;

/**
 * AuthService — Authentication Service Layer
 *
 * Sole responsibility: registration and authentication business logic.
 *
 * Governing documents:
 *   ARCHITECTURE.md         § 4.1 — Registration flow
 *   API_CONTRACT.md         § 4   — POST /api/v1/auth/register & POST /api/v1/auth/login
 *   VARIABLE_DICTIONARY.md  § 2   — RegisterRequest / RegisterResponse & LoginRequest / LoginResponse
 *   PROJECT_RULES.md        § 8.1 — Password never logged or returned
 *   DECISIONS.md            ADR-010 — Registration does NOT issue JWT tokens; Login issues JWT tokens
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // =========================================================================
    // ACTIVE METHODS
    // =========================================================================

    /**
     * Registers a new user account.
     *
     * <p>Business flow (ARCHITECTURE.md § 4.1):</p>
     * <ol>
     *   <li>Check for duplicate email — throws {@link DuplicateEmailException} if taken</li>
     *   <li>Convert {@link RegisterRequest} to {@link User} entity via {@link UserMapper}</li>
     *   <li>BCrypt-hash the raw password — raw value is discarded after this step</li>
     *   <li>Persist the user via {@link UserRepository#save(Object)}</li>
     *   <li>Convert the saved entity to {@link RegisterResponse} via {@link UserMapper}</li>
     *   <li>Return {@link RegisterResponse} — contains userId, fullName, email, message only</li>
     * </ol>
     *
     * <p>This method NEVER:</p>
     * <ul>
     *   <li>Generates a JWT or refresh token (ADR-010)</li>
     *   <li>Authenticates the user (authentication is POST /api/v1/auth/login)</li>
     *   <li>Logs the raw password or BCrypt hash (PROJECT_RULES.md § 8.1)</li>
     *   <li>Returns the password in any form (VARIABLE_DICTIONARY.md § 2.2)</li>
     * </ul>
     *
     * @param registerRequest the validated registration request DTO;
     *                        must not be null; validation is performed at controller boundary
     * @return {@link RegisterResponse} containing userId, fullName, email, and message
     * @throws DuplicateEmailException if a user with the same email already exists
     *                                 (HTTP 409 — handled by GlobalExceptionHandler)
     */
    @Transactional
    public RegisterResponse register(RegisterRequest registerRequest) {

        // Step 1 — Duplicate email check
        // Uses: userRepository.existsByEmail (VARIABLE_DICTIONARY.md: email → users.email)
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email is already registered: " + registerRequest.getEmail()
            );
        }

        // Step 2 — Map RegisterRequest → User entity
        // Password field at this point still contains the raw plaintext value from the request.
        // The next step replaces it with the BCrypt hash before the entity is ever persisted.
        User user = userMapper.toEntity(registerRequest);

        // Step 3 — Hash password
        // Raw password is used once here and is never referenced again.
        // The BCrypt hash overwrites the plaintext in the entity field.
        // PROJECT_RULES.md § 8.1: Passwords must never be stored in plaintext.
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));

        // Step 4 — Persist user
        // userId, createdAt, updatedAt are assigned by the persistence layer.
        // See: User.java @GeneratedValue, @CreationTimestamp, @UpdateTimestamp
        User savedUser = userRepository.save(user);

        // Step 5 — Map persisted entity → RegisterResponse and return
        // RegisterResponse contains: userId, fullName, email, message
        // RegisterResponse does NOT contain: password, accessToken, refreshToken (ADR-010)
        return userMapper.toRegisterResponse(savedUser);
    }

    // =========================================================================
    // FUTURE METHODS — PLACEHOLDERS ONLY
    // Do NOT implement until the corresponding DTO + Security module is generated.
    // Check MODULE_ROADMAP.md before implementing any placeholder.
    // =========================================================================

    /**
     * [PLACEHOLDER — Layer 6 (Security/JWT) pending]
     * Authenticates an existing user and issues JWT tokens.
     *
     * <p>Will implement flow:</p>
     * <ol>
     *   <li>Verify email exists — throw UnauthorizedException if not found</li>
     *   <li>BCrypt.matches(rawPassword, storedHash) — throw UnauthorizedException if mismatch</li>
     *   <li>Generate accessToken (15 min) via JwtUtil</li>
     *   <li>Generate refreshToken (7 days) via JwtUtil</li>
     *   <li>Return LoginResponse { accessToken, refreshToken, tokenType, expiresIn }</li>
     * </ol>
     *
     * <p>Generate this implementation when:</p>
     * <ul>
     *   <li>{@code dto/auth/LoginRequest.java} is generated (Layer 2)</li>
     *   <li>{@code dto/auth/LoginResponse.java} is generated (Layer 2)</li>
     *   <li>{@code security/JwtUtil.java} is generated (Layer 6)</li>
     *   <li>{@code security/UserDetailsServiceImpl.java} is generated (Layer 6)</li>
     * </ul>
     *
     * @param loginRequest the validated login request DTO (not yet generated)
     * @return LoginResponse containing JWT tokens (not yet generated)
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtService.generateToken(user.getEmail(), user.getUserId());
        long expiresIn = jwtService.getExpirationInSeconds();

        return LoginResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .message("Login successful.")
                .build();
    }

    /**
     * [PLACEHOLDER — Layer 6 (Security/JWT) pending]
     * Validates a refresh token and issues a new access token.
     *
     * <p>Generate this implementation when:</p>
     * <ul>
     *   <li>{@code dto/auth/TokenRefreshRequest.java} is generated (Layer 2)</li>
     *   <li>{@code security/JwtUtil.java} is generated (Layer 6)</li>
     * </ul>
     *
     * @param tokenRefreshRequest the refresh token request DTO (not yet generated)
     * @return LoginResponse with fresh tokens (not yet generated)
     */
    // public LoginResponse refresh(TokenRefreshRequest tokenRefreshRequest) { }
}
