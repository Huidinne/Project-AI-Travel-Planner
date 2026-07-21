package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object representing user login credentials.
 * Implemented as an immutable Java record with validation.
 *
 * @param email    the login email address
 * @param password the login password
 */
public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}
