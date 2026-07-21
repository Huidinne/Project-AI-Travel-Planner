package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.request.CreateReviewRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateReviewRequest;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.entity.Review;
import org.example.aitravelplanner_v01.entity.TripActivity;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.exception.UnauthorizedException;
import org.example.aitravelplanner_v01.mapper.ReviewMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.ReviewRepository;
import org.example.aitravelplanner_v01.repository.TripActivityRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.ReviewService;
import org.example.aitravelplanner_v01.config.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link ReviewService} enforcing visitation business rules and auto-updating destination rating statistics.
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final DestinationRepository destinationRepository;
    private final TripActivityRepository tripActivityRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public ReviewResponse createReview(CreateReviewRequest request) {
        User currentUser = getCurrentAuthenticatedUser();

        // 1. One review per user per destination
        if (reviewRepository.existsByUserIdAndDestinationId(currentUser.getId(), request.destinationId())) {
            throw new IllegalArgumentException("You have already submitted a review for this destination");
        }

        // 2. Only users who have visited (included destination in trip itineraries) can review
        List<TripActivity> activities = tripActivityRepository.findByDestinationId(request.destinationId());
        boolean hasVisited = activities.stream()
                .anyMatch(act -> act.getTripDay() != null &&
                        act.getTripDay().getTrip() != null &&
                        act.getTripDay().getTrip().getUser() != null &&
                        act.getTripDay().getTrip().getUser().getId().equals(currentUser.getId()));

        if (!hasVisited) {
            throw new IllegalArgumentException("Only travelers who have included this destination in their trip itineraries can submit a review");
        }

        Destination destination = destinationRepository.findById(request.destinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + request.destinationId()));

        Review review = Review.builder()
                .user(currentUser)
                .destination(destination)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        Review savedReview = reviewRepository.save(review);

        // 3. Automatically update average rating & review count on Destination
        updateDestinationRatingStats(request.destinationId());

        return reviewMapper.toReviewResponse(savedReview);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public ReviewResponse updateReview(Long reviewId, UpdateReviewRequest request) {
        Review review = getReviewAndVerifyOwner(reviewId);

        review.setRating(request.rating());
        review.setComment(request.comment());

        Review updatedReview = reviewRepository.save(review);

        updateDestinationRatingStats(review.getDestination().getId());

        return reviewMapper.toReviewResponse(updatedReview);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public void deleteReview(Long reviewId) {
        Review review = getReviewAndVerifyOwner(reviewId);
        Long destinationId = review.getDestination().getId();

        reviewRepository.delete(review);

        updateDestinationRatingStats(destinationId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByDestinationId(Long destinationId, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByDestinationId(destinationId, pageable);
        return reviews.map(reviewMapper::toReviewResponse);
    }

    private void updateDestinationRatingStats(Long destinationId) {
        Destination destination = destinationRepository.findById(destinationId).orElse(null);
        if (destination != null) {
            Double avgRating = reviewRepository.findAverageRatingByDestinationId(destinationId);
            long count = reviewRepository.countByDestinationId(destinationId);

            destination.setRating((avgRating != null) ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
            destination.setReviewCount((int) count);

            destinationRepository.save(destination);
        }
    }

    private Review getReviewAndVerifyOwner(Long reviewId) {
        User currentUser = getCurrentAuthenticatedUser();
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        if (!review.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to modify or delete this review");
        }
        return review;
    }

    private User getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user profile not found for email: " + email));
    }
}
