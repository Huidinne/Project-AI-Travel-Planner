package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.request.CreateTripRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateTripRequest;
import org.example.aitravelplanner_v01.dto.response.TripResponse;
import org.example.aitravelplanner_v01.dto.response.TripSummaryResponse;
import org.example.aitravelplanner_v01.entity.Trip;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * MapStruct mapper for converting {@link Trip} entities to DTO requests and responses.
 */
@Mapper(componentModel = "spring", uses = {TripDayMapper.class, BudgetMapper.class}, builder = @Builder(disableBuilder = true))
public interface TripMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "totalDays", expression = "java(calculateTotalDays(trip))")
    TripResponse toTripResponse(Trip trip);

    @Mapping(target = "totalDays", expression = "java(calculateTotalDays(trip))")
    @Mapping(target = "totalBudget", source = "budget.totalBudget")
    @Mapping(target = "estimatedCost", source = "budget.estimatedCost")
    @Mapping(target = "currency", source = "budget.currency")
    TripSummaryResponse toTripSummaryResponse(Trip trip);

    List<TripSummaryResponse> toTripSummaryResponseList(List<Trip> trips);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "tripDays", ignore = true)
    @Mapping(target = "budget", ignore = true)
    @Mapping(target = "companions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Trip toTrip(CreateTripRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "tripDays", ignore = true)
    @Mapping(target = "budget", ignore = true)
    @Mapping(target = "companions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateTripFromRequest(UpdateTripRequest request, @MappingTarget Trip trip);

    /**
     * Helper method to calculate total trip days between start and end dates.
     *
     * @param trip the trip entity
     * @return total days inclusive
     */
    default Integer calculateTotalDays(Trip trip) {
        if (trip == null || trip.getStartDate() == null || trip.getEndDate() == null) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate()) + 1;
    }
}
