package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationDetailResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.service.DestinationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST controller exposing public API endpoints for destination search, filtering, and details.
 */
@RestController
@RequestMapping("/api/v1/destinations")
@RequiredArgsConstructor
@Tag(name = "Destination Discovery Module", description = "Endpoints for searching, filtering, and discovering destinations")
public class DestinationController {

    private final DestinationService destinationService;

    @GetMapping
    @Operation(summary = "Search and filter destinations", description = "Executes multi-criteria search, filtering, sorting, and pagination across destinations catalog")
    public ApiResponse<Page<DestinationSummaryResponse>> searchDestinations(
            @Parameter(description = "Keyword search matching title, description, city, or country")
            @RequestParam(required = false) String keyword,

            @Parameter(description = "Filter by parent country ID")
            @RequestParam(required = false) Long countryId,

            @Parameter(description = "Filter by parent city ID")
            @RequestParam(required = false) Long cityId,

            @Parameter(description = "Filter by category ID")
            @RequestParam(required = false) Long categoryId,

            @Parameter(description = "Minimum average price threshold")
            @RequestParam(required = false) BigDecimal minPrice,

            @Parameter(description = "Maximum average price threshold")
            @RequestParam(required = false) BigDecimal maxPrice,

            @Parameter(description = "Minimum rating score threshold (0.0 - 5.0)")
            @RequestParam(required = false) Double minRating,

            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Field to sort by (e.g. title, averagePrice, rating, createdAt)")
            @RequestParam(defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Sort direction (asc or desc)")
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<DestinationSummaryResponse> destinations = destinationService.searchDestinations(
                keyword, countryId, cityId, categoryId, minPrice, maxPrice, minRating, pageable
        );

        return ApiResponse.success(destinations, "Destinations retrieved successfully", "/api/v1/destinations");
    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular destinations", description = "Retrieves paginated list of trending/popular destinations")
    public ApiResponse<Page<DestinationSummaryResponse>> getPopularDestinations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("rating").descending());
        Page<DestinationSummaryResponse> popular = destinationService.getPopularDestinations(pageable);
        return ApiResponse.success(popular, "Popular destinations retrieved successfully", "/api/v1/destinations/popular");
    }

    @GetMapping("/recommended")
    @Operation(summary = "Get recommended destinations", description = "Retrieves paginated list of curated/featured destinations")
    public ApiResponse<Page<DestinationSummaryResponse>> getRecommendedDestinations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("rating").descending());
        Page<DestinationSummaryResponse> recommended = destinationService.getRecommendedDestinations(pageable);
        return ApiResponse.success(recommended, "Recommended destinations retrieved successfully", "/api/v1/destinations/recommended");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get destination details by ID", description = "Retrieves complete detail payload for a destination by its ID")
    public ApiResponse<DestinationDetailResponse> getDestinationById(@PathVariable Long id) {
        DestinationDetailResponse destination = destinationService.getDestinationById(id);
        return ApiResponse.success(destination, "Destination details retrieved successfully", "/api/v1/destinations/" + id);
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get destination details by slug", description = "Retrieves complete detail payload for a destination by its URL slug")
    public ApiResponse<DestinationDetailResponse> getDestinationBySlug(@PathVariable String slug) {
        DestinationDetailResponse destination = destinationService.getDestinationBySlug(slug);
        return ApiResponse.success(destination, "Destination details retrieved successfully", "/api/v1/destinations/slug/" + slug);
    }
}
