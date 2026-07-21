package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.CityResponse;
import org.example.aitravelplanner_v01.entity.City;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link City} entity to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CityMapper {

    @Mapping(target = "countryId", source = "country.id")
    @Mapping(target = "countryName", source = "country.name")
    CityResponse toCityResponse(City city);

    List<CityResponse> toCityResponseList(List<City> cities);
}
