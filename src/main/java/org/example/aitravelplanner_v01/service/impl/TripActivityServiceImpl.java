package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.request.CreateActivityRequest;
import org.example.aitravelplanner_v01.dto.response.TripActivityResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.entity.TripActivity;
import org.example.aitravelplanner_v01.entity.TripDay;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.TripActivityMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.TripActivityRepository;
import org.example.aitravelplanner_v01.repository.TripDayRepository;
import org.example.aitravelplanner_v01.service.BudgetService;
import org.example.aitravelplanner_v01.service.TripActivityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * Implementation of {@link TripActivityService} managing itinerary activity items.
 */
@Service
@RequiredArgsConstructor
public class TripActivityServiceImpl implements TripActivityService {

    private final TripActivityRepository tripActivityRepository;
    private final TripDayRepository tripDayRepository;
    private final DestinationRepository destinationRepository;
    private final TripActivityMapper tripActivityMapper;
    private final BudgetService budgetService;

    @Override
    @Transactional
    public TripActivityResponse addActivity(CreateActivityRequest request) {
        TripDay tripDay = tripDayRepository.findById(request.tripDayId())
                .orElseThrow(() -> new ResourceNotFoundException("TripDay not found with ID: " + request.tripDayId()));

        // Validate start and end time range
        validateTimeRange(request.startTime(), request.endTime());

        // Check time overlaps on same day
        List<TripActivity> existingActivities = tripActivityRepository.findByTripDayIdOrderBySequenceOrderAsc(request.tripDayId());
        validateNoTimeOverlap(existingActivities, null, request.startTime(), request.endTime());

        Destination destination = null;
        if (request.destinationId() != null) {
            destination = destinationRepository.findById(request.destinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + request.destinationId()));
        }

        TripActivity activity = tripActivityMapper.toTripActivity(request);
        activity.setTripDay(tripDay);
        activity.setDestination(destination);
        if (activity.getEstimatedCost() == null) {
            activity.setEstimatedCost(BigDecimal.ZERO);
        }

        TripActivity savedActivity = tripActivityRepository.save(activity);

        // Recalculate trip budget
        budgetService.recalculateTripBudget(tripDay.getTrip().getId());

        return tripActivityMapper.toTripActivityResponse(savedActivity);
    }

    @Override
    @Transactional
    public TripActivityResponse updateActivity(Long activityId, CreateActivityRequest request) {
        TripActivity activity = tripActivityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("TripActivity not found with ID: " + activityId));

        validateTimeRange(request.startTime(), request.endTime());

        List<TripActivity> existingActivities = tripActivityRepository.findByTripDayIdOrderBySequenceOrderAsc(activity.getTripDay().getId());
        validateNoTimeOverlap(existingActivities, activityId, request.startTime(), request.endTime());

        if (request.destinationId() != null) {
            Destination destination = destinationRepository.findById(request.destinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + request.destinationId()));
            activity.setDestination(destination);
        } else {
            activity.setDestination(null);
        }

        if (request.customTitle() != null) {
            activity.setCustomTitle(request.customTitle());
        }
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        if (request.estimatedCost() != null) {
            activity.setEstimatedCost(request.estimatedCost());
        }
        activity.setNotes(request.notes());
        if (request.sequenceOrder() != null) {
            activity.setSequenceOrder(request.sequenceOrder());
        }

        TripActivity savedActivity = tripActivityRepository.save(activity);
        budgetService.recalculateTripBudget(activity.getTripDay().getTrip().getId());

        return tripActivityMapper.toTripActivityResponse(savedActivity);
    }

    @Override
    @Transactional
    public void deleteActivity(Long activityId) {
        TripActivity activity = tripActivityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("TripActivity not found with ID: " + activityId));
        Long tripId = activity.getTripDay().getTrip().getId();

        tripActivityRepository.delete(activity);
        budgetService.recalculateTripBudget(tripId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripActivityResponse> getActivitiesByDayId(Long tripDayId) {
        List<TripActivity> activities = tripActivityRepository.findByTripDayIdOrderBySequenceOrderAsc(tripDayId);
        return tripActivityMapper.toTripActivityResponseList(activities);
    }

    private void validateTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime != null && endTime != null && !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
    }

    private void validateNoTimeOverlap(List<TripActivity> existing, Long currentActivityId, LocalTime newStart, LocalTime newEnd) {
        if (newStart == null || newEnd == null) {
            return;
        }
        for (TripActivity act : existing) {
            if (currentActivityId != null && act.getId().equals(currentActivityId)) {
                continue;
            }
            if (act.getStartTime() != null && act.getEndTime() != null) {
                boolean overlaps = newStart.isBefore(act.getEndTime()) && newEnd.isAfter(act.getStartTime());
                if (overlaps) {
                    throw new IllegalArgumentException("Scheduled activity time overlaps with activity: " +
                            (act.getCustomTitle() != null ? act.getCustomTitle() : "existing activity"));
                }
            }
        }
    }
}
