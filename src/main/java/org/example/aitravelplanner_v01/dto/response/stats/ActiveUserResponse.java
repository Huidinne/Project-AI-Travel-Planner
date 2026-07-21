package org.example.aitravelplanner_v01.dto.response.stats;

/**
 * Data Transfer Object representing most active user statistics based on total created trips.
 */
public record ActiveUserResponse(
        Long userId,
        String fullName,
        String email,
        String avatarUrl,
        Long totalTripsCreated
) {}
