package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.RecommendationHistoryResponse;
import org.example.aitravelplanner_v01.service.RecommendationHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing API endpoints for AI recommendation history logs.
 */
@RestController
@RequestMapping("/api/v1/recommendation-history")
@RequiredArgsConstructor
@Tag(name = "AI Recommendation History Module", description = "Endpoints for viewing and deleting past AI recommendation generation logs")
public class RecommendationHistoryController {

    private final RecommendationHistoryService historyService;

    @GetMapping
    @Operation(summary = "Get user recommendation history", description = "Retrieves a paginated list of past AI generation runs for the authenticated user")
    public ApiResponse<Page<RecommendationHistoryResponse>> getUserHistory(
            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<RecommendationHistoryResponse> history = historyService.getUserHistory(pageable);
        return ApiResponse.success(history, "Recommendation history retrieved successfully", "/api/v1/recommendation-history");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get recommendation history details", description = "Retrieves prompt and response payload for a specific history log entry")
    public ApiResponse<RecommendationHistoryResponse> getHistoryById(@PathVariable Long id) {
        RecommendationHistoryResponse response = historyService.getHistoryById(id);
        return ApiResponse.success(response, "Recommendation history entry retrieved", "/api/v1/recommendation-history/" + id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete recommendation history entry", description = "Deletes an AI recommendation history entry")
    public ApiResponse<Void> deleteHistory(@PathVariable Long id) {
        historyService.deleteHistory(id);
        return ApiResponse.success(null, "Recommendation history entry deleted", "/api/v1/recommendation-history/" + id);
    }
}
