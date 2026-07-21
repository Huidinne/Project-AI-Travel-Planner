package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing user review details.
 */
public record ReviewResponse(
        Long id,
        Long destinationId,
        Long userId,
        String userFullName,
        String userAvatarUrl,
        Double rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
