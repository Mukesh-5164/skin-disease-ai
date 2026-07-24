package com.skinai.repository;

import com.skinai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Finds a user by their email address.
     * Used during authentication and duplicate-email validation.
     *
     * @param email the email address to search — maps to users.email
     * @return an Optional containing the User if found, empty otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a user with the given email already exists.
     * Used during registration to prevent duplicate accounts.
     *
     * @param email the email address to check — maps to users.email
     * @return true if a user with this email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a user by their UUID primary key.
     * Explicit named method for code readability at service call sites.
     * Functionally equivalent to the inherited findById(UUID).
     *
     * @param userId the UUID primary key — maps to users.user_id
     * @return an Optional containing the User if found, empty otherwise
     */
    Optional<User> findByUserId(UUID userId);
}
