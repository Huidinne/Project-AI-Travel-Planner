package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateReviewRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateReviewRequest;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface specifying business logic for destination ratings and reviews.
 */
public interface ReviewService {

    /**
     * Submits a new review for a destination.
     *
     * @param request creation parameters
     * @return review response record
     */
    ReviewResponse createReview(CreateReviewRequest request);

    /**
     * Updates an existing review written by the authenticated user.
     *
     * @param reviewId the review ID
     * @param request  update parameters
     * @return updated review response record
     */
    ReviewResponse updateReview(Long reviewId, UpdateReviewRequest request);

    /**
     * Deletes a review written by the authenticated user.
     *
     * @param reviewId the review ID
     */
    void deleteReview(Long reviewId);

    /**
     * Retrieves paginated reviews for a destination.
     *
     * @param destinationId the destination ID
     * @param pageable      pagination parameters
     * @return page of review responses
     */
    Page<ReviewResponse> getReviewsByDestinationId(Long destinationId, Pageable pageable);
}
