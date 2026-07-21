package org.example.aitravelplanner_v01.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Data Transfer Object for standard destination listings.
 */
public record DestinationResponse(
        Long id,
        String title,
        String slug,
        String shortDescription,
        BigDecimal averagePrice,
        Double rating,
        Integer reviewCount,
        Boolean isPopular,
        Boolean isFeatured,
        Double latitude,
        Double longitude,
        String primaryImageUrl,
        CityResponse city,
        List<CategoryResponse> categories
) {}
