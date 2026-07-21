package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.dto.request.CreateTripRequest;
import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateTripRequest;
import org.example.aitravelplanner_v01.dto.response.TripResponse;
import org.example.aitravelplanner_v01.dto.response.TripSummaryResponse;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.example.aitravelplanner_v01.entity.Budget;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.entity.TripDay;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.exception.UnauthorizedException;
import org.example.aitravelplanner_v01.mapper.TripMapper;
import org.example.aitravelplanner_v01.repository.BudgetRepository;
import org.example.aitravelplanner_v01.repository.TripDayRepository;
import org.example.aitravelplanner_v01.repository.TripRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.AIRecommendationService;
import org.example.aitravelplanner_v01.service.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link TripService} managing overall trip planning lifecycle and business rules.
 */
@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final TripDayRepository tripDayRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final TripMapper tripMapper;
    private final AIRecommendationService aiRecommendationService;

    @Override
    @Transactional
    public TripResponse createTrip(CreateTripRequest request) {
        User currentUser = getCurrentAuthenticatedUser();

        if (request.startDate().isAfter(request.endDate())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        Trip trip = tripMapper.toTrip(request);
        trip.setUser(currentUser);
        trip.setStatus(TripStatus.PLANNED);

        Trip savedTrip = tripRepository.save(trip);

        // 1. Automatically generate daily itinerary schedule records
        generateTripDays(savedTrip);

        // 2. Automatically initialize budget record
        BigDecimal totalBudget = (request.totalBudget() != null) ? request.totalBudget() : BigDecimal.ZERO;
        String currency = (request.currency() != null && !request.currency().isBlank()) ? request.currency() : "USD";

        Budget budget = Budget.builder()
                .trip(savedTrip)
                .totalBudget(totalBudget)
                .estimatedCost(BigDecimal.ZERO)
                .actualCost(BigDecimal.ZERO)
                .currency(currency)
                .build();
        budgetRepository.save(budget);
        savedTrip.setBudget(budget);

        return tripMapper.toTripResponse(savedTrip);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TripSummaryResponse> getUserTrips(Pageable pageable) {
        User currentUser = getCurrentAuthenticatedUser();
        Page<Trip> trips = tripRepository.findByUserId(currentUser.getId(), pageable);
        return trips.map(tripMapper::toTripSummaryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TripSummaryResponse> getUserTripsByStatus(TripStatus status, Pageable pageable) {
        User currentUser = getCurrentAuthenticatedUser();
        Page<Trip> trips = tripRepository.findByUserIdAndStatus(currentUser.getId(), status, pageable);
        return trips.map(tripMapper::toTripSummaryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TripResponse getTripById(Long id) {
        Trip trip = getTripAndVerifyOwner(id);
        return tripMapper.toTripResponse(trip);
    }

    @Override
    @Transactional(readOnly = true)
    public AiItineraryRecommendationResponse generateAiItinerary(Long id, TravelerPreferencesRequest preferences, String providerName) {
        Trip trip = getTripAndVerifyOwner(id);
        String resolvedProvider = (providerName == null || providerName.isBlank()) ? "GEMINI" : providerName;
        return aiRecommendationService.generateItinerary(trip, preferences, resolvedProvider);
    }

    @Override
    @Transactional
    public TripResponse updateTrip(Long id, UpdateTripRequest request) {
        Trip trip = getTripAndVerifyOwner(id);

        if (request.startDate().isAfter(request.endDate())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        boolean datesChanged = !trip.getStartDate().equals(request.startDate()) || !trip.getEndDate().equals(request.endDate());

        tripMapper.updateTripFromRequest(request, trip);

        if (datesChanged) {
            tripDayRepository.deleteByTripId(trip.getId());
            trip.getTripDays().clear();
            generateTripDays(trip);
        }

        Trip savedTrip = tripRepository.save(trip);
        return tripMapper.toTripResponse(savedTrip);
    }

    @Override
    @Transactional
    public void deleteTrip(Long id) {
        Trip trip = getTripAndVerifyOwner(id);
        tripRepository.delete(trip);
    }

    @Override
    @Transactional(readOnly = true)
    public TripResponse getTripSummary(Long id) {
        Trip trip = getTripAndVerifyOwner(id);
        return tripMapper.toTripResponse(trip);
    }

    private void generateTripDays(Trip trip) {
        long daysCount = ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate()) + 1;
        List<TripDay> tripDays = new ArrayList<>();

        for (int i = 0; i < daysCount; i++) {
            int dayIndex = i + 1;
            LocalDate currentDate = trip.getStartDate().plusDays(i);

            TripDay day = TripDay.builder()
                    .trip(trip)
                    .dayIndex(dayIndex)
                    .date(currentDate)
                    .title("Day " + dayIndex)
                    .build();
            tripDays.add(day);
        }
        List<TripDay> savedDays = tripDayRepository.saveAll(tripDays);
        trip.setTripDays(savedDays);
    }

    private Trip getTripAndVerifyOwner(Long tripId) {
        User currentUser = getCurrentAuthenticatedUser();
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        if (!trip.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to access or modify this trip");
        }
        return trip;
    }

    private User getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user profile not found for email: " + email));
    }
}