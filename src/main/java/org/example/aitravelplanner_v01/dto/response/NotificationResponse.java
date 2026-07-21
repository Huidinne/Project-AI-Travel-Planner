package org.example.aitravelplanner_v01.dto.response;

import org.example.aitravelplanner_v01.common.enums.NotificationType;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing a system notification.
 */
public record NotificationResponse(
        Long id,
        Long userId,
        String title,
        String message,
        NotificationType type,
        Boolean isRead,
        String actionUrl,
        LocalDateTime createdAt
) {}
