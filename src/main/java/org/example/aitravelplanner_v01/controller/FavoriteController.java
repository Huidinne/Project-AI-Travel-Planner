package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.service.FavoriteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing API endpoints for user favorite destination bookmarks.
 */
@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
@Tag(name = "User Favorites Module", description = "Endpoints for bookmarking and managing user favorite destinations")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{destinationId}")
    @Operation(summary = "Add destination to favorites", description = "Bookmarks a catalog destination to the authenticated user's favorites list")
    public ApiResponse<Void> addFavorite(@PathVariable Long destinationId) {
        favoriteService.addFavorite(destinationId);
        return ApiResponse.success(null, "Destination added to favorites", "/api/v1/favorites/" + destinationId);
    }

    @DeleteMapping("/{destinationId}")
    @Operation(summary = "Remove destination from favorites", description = "Removes a bookmarked destination from the authenticated user's favorites list")
    public ApiResponse<Void> removeFavorite(@PathVariable Long destinationId) {
        favoriteService.removeFavorite(destinationId);
        return ApiResponse.success(null, "Destination removed from favorites", "/api/v1/favorites/" + destinationId);
    }

    @GetMapping
    @Operation(summary = "Get user favorite destinations", description = "Retrieves a paginated list of favorited destination summary cards for the authenticated user")
    public ApiResponse<Page<DestinationSummaryResponse>> getUserFavorites(
            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<DestinationSummaryResponse> favorites = favoriteService.getUserFavorites(pageable);
        return ApiResponse.success(favorites, "Favorites retrieved successfully", "/api/v1/favorites");
    }

    @GetMapping("/check/{destinationId}")
    @Operation(summary = "Check if destination is favorited", description = "Returns true if destination is in the authenticated user's favorites")
    public ApiResponse<Boolean> isFavorite(@PathVariable Long destinationId) {
        boolean isFav = favoriteService.isFavorite(destinationId);
        return ApiResponse.success(isFav, "Favorite status checked", "/api/v1/favorites/check/" + destinationId);
    }
}
