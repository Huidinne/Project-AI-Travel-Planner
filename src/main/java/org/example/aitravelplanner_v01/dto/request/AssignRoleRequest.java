package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 * Data Transfer Object for assigning roles to a user.
 */
public record AssignRoleRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotEmpty(message = "At least one role name is required")
        Set<String> roleNames
) {}
