package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateReviewRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateReviewRequest;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.entity.*;
import org.example.aitravelplanner_v01.mapper.ReviewMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.ReviewRepository;
import org.example.aitravelplanner_v01.repository.TripActivityRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private TripActivityRepository tripActivityRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private User user;
    private Destination destination;
    private Review review;
    private TripActivity activity;
    private ReviewResponse reviewResponse;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@example.com", "password")
        );

        user = User.builder().id(1L).email("user@example.com").firstName("John").lastName("Doe").build();
        destination = Destination.builder().id(100L).title("Golden Bridge").rating(4.5).reviewCount(10).build();

        Trip trip = Trip.builder().id(50L).user(user).build();
        TripDay tripDay = TripDay.builder().id(500L).trip(trip).build();
        activity = TripActivity.builder().id(5000L).tripDay(tripDay).destination(destination).build();

        review = Review.builder().id(10L).user(user).destination(destination).rating(5.0).comment("Stunning bridge!").build();
        reviewResponse = new ReviewResponse(10L, 100L, 1L, "John Doe", null, 5.0, "Stunning bridge!", null, null);
    }

    @Test
    void createReview_Success() {
        CreateReviewRequest request = new CreateReviewRequest(100L, 5.0, "Stunning bridge!");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(reviewRepository.existsByUserIdAndDestinationId(1L, 100L)).thenReturn(false);
        when(tripActivityRepository.findByDestinationId(100L)).thenReturn(List.of(activity));
        when(destinationRepository.findById(100L)).thenReturn(Optional.of(destination));
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        when(reviewMapper.toReviewResponse(review)).thenReturn(reviewResponse);

        ReviewResponse result = reviewService.createReview(request);

        assertNotNull(result);
        assertEquals(5.0, result.rating());
        verify(destinationRepository, times(1)).save(destination);
    }

    @Test
    void createReview_NotVisited_ThrowsException() {
        CreateReviewRequest request = new CreateReviewRequest(100L, 5.0, "Stunning bridge!");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(reviewRepository.existsByUserIdAndDestinationId(1L, 100L)).thenReturn(false);
        when(tripActivityRepository.findByDestinationId(100L)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(request));
    }

    @Test
    void createReview_Duplicate_ThrowsException() {
        CreateReviewRequest request = new CreateReviewRequest(100L, 5.0, "Stunning bridge!");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(reviewRepository.existsByUserIdAndDestinationId(1L, 100L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(request));
    }

    @Test
    void updateReview_Success() {
        UpdateReviewRequest request = new UpdateReviewRequest(4.5, "Updated comment");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));
        when(reviewRepository.save(review)).thenReturn(review);
        when(destinationRepository.findById(100L)).thenReturn(Optional.of(destination));
        when(reviewMapper.toReviewResponse(review)).thenReturn(reviewResponse);

        ReviewResponse result = reviewService.updateReview(10L, request);

        assertNotNull(result);
        verify(reviewRepository, times(1)).save(review);
    }

    @Test
    void deleteReview_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));
        when(destinationRepository.findById(100L)).thenReturn(Optional.of(destination));

        reviewService.deleteReview(10L);

        verify(reviewRepository, times(1)).delete(review);
    }

    @Test
    void getReviewsByDestinationId_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Review> reviewPage = new PageImpl<>(List.of(review), pageable, 1);

        when(reviewRepository.findByDestinationId(100L, pageable)).thenReturn(reviewPage);
        when(reviewMapper.toReviewResponse(review)).thenReturn(reviewResponse);

        Page<ReviewResponse> result = reviewService.getReviewsByDestinationId(100L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
