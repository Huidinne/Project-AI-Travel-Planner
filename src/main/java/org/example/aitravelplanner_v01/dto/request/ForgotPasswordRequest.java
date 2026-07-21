package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object for initiating password recovery workflows.
 * Implemented as an immutable Java record with validation.
 *
 * @param email the target account email address
 */
public record ForgotPasswordRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email
) {}
