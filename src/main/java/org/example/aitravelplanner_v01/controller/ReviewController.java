package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.CreateReviewRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateReviewRequest;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing API endpoints for destination ratings and user reviews.
 */
@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Destination Review Module", description = "Endpoints for submitting, updating, and viewing user ratings & reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Submit a destination review", description = "Submits a rating and comment for a visited destination")
    public ApiResponse<ReviewResponse> createReview(@Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse response = reviewService.createReview(request);
        return ApiResponse.success(response, "Review submitted successfully", "/api/v1/reviews");
    }

    @PutMapping("/{reviewId}")
    @Operation(summary = "Update review", description = "Updates a rating score or comment for a review written by the authenticated user")
    public ApiResponse<ReviewResponse> updateReview(@PathVariable Long reviewId, @Valid @RequestBody UpdateReviewRequest request) {
        ReviewResponse response = reviewService.updateReview(reviewId, request);
        return ApiResponse.success(response, "Review updated successfully", "/api/v1/reviews/" + reviewId);
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete review", description = "Deletes a review written by the authenticated user and updates average destination rating")
    public ApiResponse<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ApiResponse.success(null, "Review deleted successfully", "/api/v1/reviews/" + reviewId);
    }

    @GetMapping("/destination/{destinationId}")
    @Operation(summary = "Get destination reviews", description = "Retrieves a paginated list of reviews written for a specific catalog destination")
    public ApiResponse<Page<ReviewResponse>> getReviewsByDestinationId(
            @PathVariable Long destinationId,

            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReviewResponse> reviews = reviewService.getReviewsByDestinationId(destinationId, pageable);
        return ApiResponse.success(reviews, "Destination reviews retrieved successfully", "/api/v1/reviews/destination/" + destinationId);
    }
}
