package org.example.aitravelplanner_v01.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for complete destination detail views.
 */
public record DestinationDetailResponse(
        Long id,
        String title,
        String slug,
        String shortDescription,
        String detailedDescription,
        BigDecimal averagePrice,
        Double rating,
        Integer reviewCount,
        Boolean isPopular,
        Boolean isFeatured,
        Double latitude,
        Double longitude,
        CityResponse city,
        List<CategoryResponse> categories,
        List<DestinationImageResponse> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
