package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.TripDayResponse;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.entity.TripDay;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.TripDayMapper;
import org.example.aitravelplanner_v01.repository.TripDayRepository;
import org.example.aitravelplanner_v01.repository.TripRepository;
import org.example.aitravelplanner_v01.service.TripDayService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementation of {@link TripDayService} managing daily itinerary schedules.
 */
@Service
@RequiredArgsConstructor
public class TripDayServiceImpl implements TripDayService {

    private final TripDayRepository tripDayRepository;
    private final TripRepository tripRepository;
    private final TripDayMapper tripDayMapper;

    @Override
    @Transactional
    public TripDayResponse addDayToTrip(Long tripId, String title, String notes) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        List<TripDay> existingDays = tripDayRepository.findByTripIdOrderByDayIndexAsc(tripId);
        int nextDayIndex = existingDays.size() + 1;
        LocalDate nextDate = (existingDays.isEmpty())
                ? trip.getStartDate()
                : existingDays.get(existingDays.size() - 1).getDate().plusDays(1);

        TripDay tripDay = TripDay.builder()
                .trip(trip)
                .dayIndex(nextDayIndex)
                .date(nextDate)
                .title(title)
                .notes(notes)
                .build();

        TripDay savedDay = tripDayRepository.save(tripDay);
        return tripDayMapper.toTripDayResponse(savedDay);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripDayResponse> getDaysByTripId(Long tripId) {
        List<TripDay> tripDays = tripDayRepository.findByTripIdOrderByDayIndexAsc(tripId);
        return tripDayMapper.toTripDayResponseList(tripDays);
    }

    @Override
    @Transactional(readOnly = true)
    public TripDayResponse getDayById(Long dayId) {
        TripDay tripDay = tripDayRepository.findById(dayId)
                .orElseThrow(() -> new ResourceNotFoundException("TripDay not found with ID: " + dayId));
        return tripDayMapper.toTripDayResponse(tripDay);
    }
}
