package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.CountryResponse;
import org.example.aitravelplanner_v01.entity.Country;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for converting {@link Country} entity to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CountryMapper {

    CountryResponse toCountryResponse(Country country);

    List<CountryResponse> toCountryResponseList(List<Country> countries);
}
