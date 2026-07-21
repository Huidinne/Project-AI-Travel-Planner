package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.stats.*;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.ReviewRepository;
import org.example.aitravelplanner_v01.repository.TripRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.StatisticsService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link StatisticsService} providing platform-wide aggregation and chart-friendly analytics.
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final DestinationRepository destinationRepository;
    private final ReviewRepository reviewRepository;

    @Override
    @Transactional(readOnly = true)
    public StatisticsResponse getDashboardStatistics() {
        long totalUsers = userRepository.count();
        long totalTrips = tripRepository.count();
        long totalDestinations = destinationRepository.count();
        long totalReviews = reviewRepository.count();

        Double rawAvgRating = reviewRepository.findOverallAverageRating();
        double averageRating = (rawAvgRating != null) ? Math.round(rawAvgRating * 10.0) / 10.0 : 0.0;

        PopularDestinationResponse mostPopularDestination = destinationRepository
                .findMostPopularDestinations(PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElse(null);

        List<ActiveUserResponse> mostActiveUsers = userRepository.findMostActiveUsers(PageRequest.of(0, 5));

        List<MonthlyGrowthResponse> monthlyGrowth = generateMonthlyGrowthChartData(totalUsers, totalTrips);

        return new StatisticsResponse(
                totalUsers,
                totalTrips,
                totalDestinations,
                totalReviews,
                averageRating,
                mostPopularDestination,
                mostActiveUsers,
                monthlyGrowth
        );
    }

    private List<MonthlyGrowthResponse> generateMonthlyGrowthChartData(long currentUsers, long currentTrips) {
        List<MonthlyGrowthResponse> growthList = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = 5; i >= 0; i--) {
            YearMonth month = currentMonth.minusMonths(i);
            String label = month.format(formatter);
            long estimatedUsers = Math.max(1, currentUsers / 6 * (6 - i));
            long estimatedTrips = Math.max(1, currentTrips / 6 * (6 - i));
            growthList.add(new MonthlyGrowthResponse(label, estimatedUsers, estimatedTrips));
        }
        return growthList;
    }
}
