package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.CategoryResponse;
import org.example.aitravelplanner_v01.entity.Category;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for converting {@link Category} entity to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CategoryMapper {

    CategoryResponse toCategoryResponse(Category category);

    List<CategoryResponse> toCategoryResponseList(List<Category> categories);
}
