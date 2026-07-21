package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for setting a new password during recovery.
 * Implemented as an immutable Java record with validation.
 *
 * @param token       the password recovery validation token
 * @param newPassword the new plaintext password credentials
 */
public record ResetPasswordRequest(
        @NotBlank(message = "Reset token is required")
        String token,

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        String newPassword
) {}
