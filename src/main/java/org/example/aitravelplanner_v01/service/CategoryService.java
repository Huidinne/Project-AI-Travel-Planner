package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.CategoryResponse;

import java.util.List;

/**
 * Service interface specifying business logic for Category queries.
 */
public interface CategoryService {

    /**
     * Retrieves all taxonomy categories.
     *
     * @return list of category responses
     */
    List<CategoryResponse> getAllCategories();

    /**
     * Retrieves a category by its primary key ID.
     *
     * @param id the category ID
     * @return category response
     */
    CategoryResponse getCategoryById(Long id);

    /**
     * Retrieves a category by its unique URL slug.
     *
     * @param slug the category slug
     * @return category response
     */
    CategoryResponse getCategoryBySlug(String slug);
}
