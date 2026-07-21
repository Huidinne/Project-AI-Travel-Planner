package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.RecommendationHistoryResponse;
import org.example.aitravelplanner_v01.entity.RecommendationHistory;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link RecommendationHistory} entities to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface RecommendationHistoryMapper {

    @Mapping(target = "userId", source = "user.id")
    RecommendationHistoryResponse toResponse(RecommendationHistory history);

    List<RecommendationHistoryResponse> toResponseList(List<RecommendationHistory> histories);
}
