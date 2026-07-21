package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.request.CreateActivityRequest;
import org.example.aitravelplanner_v01.dto.response.TripActivityResponse;
import org.example.aitravelplanner_v01.entity.TripActivity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link TripActivity} entity to DTO requests and responses.
 */
@Mapper(componentModel = "spring", uses = {DestinationMapper.class}, builder = @Builder(disableBuilder = true))
public interface TripActivityMapper {

    @Mapping(target = "tripDayId", source = "tripDay.id")
    TripActivityResponse toTripActivityResponse(TripActivity activity);

    List<TripActivityResponse> toTripActivityResponseList(List<TripActivity> activities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tripDay", ignore = true)
    @Mapping(target = "destination", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    TripActivity toTripActivity(CreateActivityRequest request);
}
