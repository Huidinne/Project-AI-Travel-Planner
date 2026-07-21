package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object containing profile modification details.
 * Implemented as an immutable Java record with validation.
 *
 * @param firstName         the updated first name
 * @param lastName          the updated last name
 * @param phoneNumber       the updated phone number
 * @param profilePictureUrl the updated profile picture URL
 */
public record ProfileRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        String lastName,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 255, message = "Profile picture URL must not exceed 255 characters")
        String profilePictureUrl
) {}
