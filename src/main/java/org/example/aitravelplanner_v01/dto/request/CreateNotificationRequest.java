package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.aitravelplanner_v01.common.enums.NotificationType;

/**
 * Data Transfer Object for creating a system notification.
 */
public record CreateNotificationRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotBlank(message = "Notification title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Notification message is required")
        String message,

        @NotNull(message = "Notification type is required")
        NotificationType type,

        @Size(max = 255, message = "Action URL must not exceed 255 characters")
        String actionUrl
) {}
