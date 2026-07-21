package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object containing parameters to update avatar profile images.
 */
public record UpdateAvatarRequest(
        @NotBlank(message = "Avatar URL must not be empty")
        String avatarUrl
) {}
