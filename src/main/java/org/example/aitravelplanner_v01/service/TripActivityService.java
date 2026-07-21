package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateActivityRequest;
import org.example.aitravelplanner_v01.dto.response.TripActivityResponse;

import java.util.List;

/**
 * Service interface specifying business logic for itinerary activities.
 */
public interface TripActivityService {

    /**
     * Adds an activity to a specific trip day.
     *
     * @param request creation parameters
     * @return created activity response record
     */
    TripActivityResponse addActivity(CreateActivityRequest request);

    /**
     * Updates an existing activity.
     *
     * @param activityId the activity ID
     * @param request    update parameters
     * @return updated activity response record
     */
    TripActivityResponse updateActivity(Long activityId, CreateActivityRequest request);

    /**
     * Deletes an activity by ID.
     *
     * @param activityId the activity ID
     */
    void deleteActivity(Long activityId);

    /**
     * Retrieves all activities scheduled for a specific trip day.
     *
     * @param tripDayId the trip day ID
     * @return list of activity response records
     */
    List<TripActivityResponse> getActivitiesByDayId(Long tripDayId);
}
