package org.example.aitravelplanner_v01.dto.response;

import java.math.BigDecimal;

/**
 * Data Transfer Object for lightweight destination card summaries.
 */
public record DestinationSummaryResponse(
        Long id,
        String title,
        String slug,
        String shortDescription,
        BigDecimal averagePrice,
        Double rating,
        Integer reviewCount,
        Boolean isPopular,
        Boolean isFeatured,
        String primaryImageUrl,
        String cityName,
        String countryName
) {}
