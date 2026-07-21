package org.example.aitravelplanner_v01.dto.request;

import java.util.List;

/**
 * Data Transfer Object representing traveler preferences for AI prompt construction.
 */
public record TravelerPreferencesRequest(
        String pace,
        List<String> interests,
        String accommodationType,
        String dietaryRestrictions,
        String transportationMode
) {}
