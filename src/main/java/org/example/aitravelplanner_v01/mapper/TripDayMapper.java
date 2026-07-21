package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.TripDayResponse;
import org.example.aitravelplanner_v01.entity.TripDay;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for converting {@link TripDay} entity to DTO responses.
 */
@Mapper(componentModel = "spring", uses = {TripActivityMapper.class}, builder = @Builder(disableBuilder = true))
public interface TripDayMapper {

    TripDayResponse toTripDayResponse(TripDay tripDay);

    List<TripDayResponse> toTripDayResponseList(List<TripDay> tripDays);
}
