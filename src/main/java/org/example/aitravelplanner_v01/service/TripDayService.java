package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.TripDayResponse;

import java.util.List;

/**
 * Service interface specifying business logic for trip days.
 */
public interface TripDayService {

    /**
     * Adds an extra custom day or note to a trip.
     *
     * @param tripId the parent trip ID
     * @param title  optional daily header title
     * @param notes  optional daily notes
     * @return created trip day response record
     */
    TripDayResponse addDayToTrip(Long tripId, String title, String notes);

    /**
     * Retrieves all days belonging to a specific trip ID.
     *
     * @param tripId the parent trip ID
     * @return ordered list of trip day response records
     */
    List<TripDayResponse> getDaysByTripId(Long tripId);

    /**
     * Retrieves a trip day by ID.
     *
     * @param dayId the trip day ID
     * @return trip day response record
     */
    TripDayResponse getDayById(Long dayId);
}
