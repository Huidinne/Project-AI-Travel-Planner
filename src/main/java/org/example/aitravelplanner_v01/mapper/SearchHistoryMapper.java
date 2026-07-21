package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.SearchHistoryResponse;
import org.example.aitravelplanner_v01.entity.SearchHistory;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link SearchHistory} entities to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface SearchHistoryMapper {

    @Mapping(target = "userId", source = "user.id")
    SearchHistoryResponse toResponse(SearchHistory history);

    List<SearchHistoryResponse> toResponseList(List<SearchHistory> histories);
}
