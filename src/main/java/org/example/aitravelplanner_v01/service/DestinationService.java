package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.DestinationDetailResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

/**
 * Service interface specifying core business logic for Destination queries, filtering, and curation.
 */
public interface DestinationService {

    /**
     * Executes multi-criteria dynamic search and filtering for destinations with pagination.
     *
     * @param keyword    text search term across title/description/city/country
     * @param countryId  filter by country ID
     * @param cityId     filter by city ID
     * @param categoryId filter by category ID
     * @param minPrice   minimum price filter
     * @param maxPrice   maximum price filter
     * @param minRating  minimum rating filter
     * @param pageable   pagination and sorting criteria
     * @return paginated list of destination summaries
     */
    Page<DestinationSummaryResponse> searchDestinations(
            String keyword,
            Long countryId,
            Long cityId,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Double minRating,
            Pageable pageable
    );

    /**
     * Retrieves detailed information for a single destination by its ID.
     *
     * @param id the destination ID
     * @return full destination detail response
     */
    DestinationDetailResponse getDestinationById(Long id);

    /**
     * Retrieves detailed information for a single destination by its URL slug.
     *
     * @param slug the URL slug
     * @return full destination detail response
     */
    DestinationDetailResponse getDestinationBySlug(String slug);

    /**
     * Retrieves paginated popular destinations.
     *
     * @param pageable pagination parameters
     * @return page of popular destination summaries
     */
    Page<DestinationSummaryResponse> getPopularDestinations(Pageable pageable);

    /**
     * Retrieves paginated recommended/featured destinations.
     *
     * @param pageable pagination parameters
     * @return page of recommended destination summaries
     */
    Page<DestinationSummaryResponse> getRecommendedDestinations(Pageable pageable);
}
