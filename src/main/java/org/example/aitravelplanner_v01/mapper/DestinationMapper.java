package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.*;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.entity.DestinationImage;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link Destination} entities to DTO responses.
 */
@Mapper(componentModel = "spring", uses = {CityMapper.class, CategoryMapper.class}, builder = @Builder(disableBuilder = true))
public interface DestinationMapper {

    @Mapping(target = "primaryImageUrl", expression = "java(extractPrimaryImageUrl(destination))")
    @Mapping(target = "cityName", source = "city.name")
    @Mapping(target = "countryName", source = "city.country.name")
    DestinationSummaryResponse toDestinationSummaryResponse(Destination destination);

    List<DestinationSummaryResponse> toDestinationSummaryResponseList(List<Destination> destinations);

    @Mapping(target = "primaryImageUrl", expression = "java(extractPrimaryImageUrl(destination))")
    DestinationResponse toDestinationResponse(Destination destination);

    List<DestinationResponse> toDestinationResponseList(List<Destination> destinations);

    DestinationDetailResponse toDestinationDetailResponse(Destination destination);

    DestinationImageResponse toDestinationImageResponse(DestinationImage image);

    List<DestinationImageResponse> toDestinationImageResponseList(List<DestinationImage> images);

    /**
     * Helper method to extract the primary cover image URL or fall back to the first available image.
     *
     * @param destination the destination entity
     * @return the primary image URL or null if no images exist
     */
    default String extractPrimaryImageUrl(Destination destination) {
        if (destination == null || destination.getImages() == null || destination.getImages().isEmpty()) {
            return null;
        }
        return destination.getImages().stream()
                .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                .map(DestinationImage::getImageUrl)
                .findFirst()
                .orElseGet(() -> destination.getImages().get(0).getImageUrl());
    }
}
