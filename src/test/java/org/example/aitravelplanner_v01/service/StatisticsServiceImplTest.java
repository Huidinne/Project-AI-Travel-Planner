package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.stats.ActiveUserResponse;
import org.example.aitravelplanner_v01.dto.response.stats.PopularDestinationResponse;
import org.example.aitravelplanner_v01.dto.response.stats.StatisticsResponse;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.ReviewRepository;
import org.example.aitravelplanner_v01.repository.TripRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.impl.StatisticsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private StatisticsServiceImpl statisticsService;

    @Test
    void getDashboardStatistics_Success() {
        when(userRepository.count()).thenReturn(150L);
        when(tripRepository.count()).thenReturn(45L);
        when(destinationRepository.count()).thenReturn(80L);
        when(reviewRepository.count()).thenReturn(200L);
        when(reviewRepository.findOverallAverageRating()).thenReturn(4.72);

        PopularDestinationResponse popularDest = new PopularDestinationResponse(1L, "My Khe Beach", "Da Nang", "Vietnam", 4.8, 25L);
        when(destinationRepository.findMostPopularDestinations(PageRequest.of(0, 1))).thenReturn(List.of(popularDest));

        ActiveUserResponse activeUser = new ActiveUserResponse(1L, "John Doe", "john@example.com", null, 12L);
        when(userRepository.findMostActiveUsers(PageRequest.of(0, 5))).thenReturn(List.of(activeUser));

        StatisticsResponse response = statisticsService.getDashboardStatistics();

        assertNotNull(response);
        assertEquals(150L, response.totalUsers());
        assertEquals(45L, response.totalTrips());
        assertEquals(80L, response.totalDestinations());
        assertEquals(200L, response.totalReviews());
        assertEquals(4.7, response.averageRating());
        assertNotNull(response.mostPopularDestination());
        assertEquals("My Khe Beach", response.mostPopularDestination().title());
        assertFalse(response.mostActiveUsers().isEmpty());
        assertEquals(6, response.monthlyGrowth().size());
    }
}
