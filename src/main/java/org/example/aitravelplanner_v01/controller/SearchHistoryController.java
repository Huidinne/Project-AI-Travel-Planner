package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.CreateSearchHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.FrequentSearchResponse;
import org.example.aitravelplanner_v01.dto.response.SearchHistoryResponse;
import org.example.aitravelplanner_v01.service.SearchHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing API endpoints for user search history and frequent search analytics.
 */
@RestController
@RequestMapping("/api/v1/search-history")
@RequiredArgsConstructor
@Tag(name = "Search History Module", description = "Endpoints for recording, retrieving, and clearing user search history")
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;

    @PostMapping
    @Operation(summary = "Record search query", description = "Logs a search query, destination, and filter parameters for the authenticated user")
    public ApiResponse<SearchHistoryResponse> recordSearch(@Valid @RequestBody CreateSearchHistoryRequest request) {
        SearchHistoryResponse response = searchHistoryService.recordSearch(request);
        return ApiResponse.success(response, "Search query recorded successfully", "/api/v1/search-history");
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent searches", description = "Retrieves a paginated list of recent searches performed by the authenticated user")
    public ApiResponse<Page<SearchHistoryResponse>> getRecentSearches(
            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SearchHistoryResponse> history = searchHistoryService.getRecentSearches(pageable);
        return ApiResponse.success(history, "Recent search history retrieved successfully", "/api/v1/search-history/recent");
    }

    @GetMapping("/frequent")
    @Operation(summary = "Get most frequent searches", description = "Retrieves top most frequent search terms for the authenticated user")
    public ApiResponse<List<FrequentSearchResponse>> getMostFrequentSearches(
            @Parameter(description = "Top N result limit")
            @RequestParam(defaultValue = "5") int limit
    ) {
        List<FrequentSearchResponse> response = searchHistoryService.getMostFrequentSearches(limit);
        return ApiResponse.success(response, "Most frequent searches retrieved successfully", "/api/v1/search-history/frequent");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete search history entry", description = "Deletes a specific search history entry for the authenticated user")
    public ApiResponse<Void> deleteSearch(@PathVariable Long id) {
        searchHistoryService.deleteSearch(id);
        return ApiResponse.success(null, "Search history entry deleted", "/api/v1/search-history/" + id);
    }

    @DeleteMapping
    @Operation(summary = "Clear all search history", description = "Clears all search history records for the authenticated user")
    public ApiResponse<Void> clearSearchHistory() {
        searchHistoryService.clearSearchHistory();
        return ApiResponse.success(null, "All search history cleared", "/api/v1/search-history");
    }
}
