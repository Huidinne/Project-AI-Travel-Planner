package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Category} database operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Finds a category by its unique URL slug.
     *
     * @param slug the category slug
     * @return an {@link Optional} containing the category if found
     */
    Optional<Category> findBySlug(String slug);

    /**
     * Finds a category by its unique display name.
     *
     * @param name the category name
     * @return an {@link Optional} containing the category if found
     */
    Optional<Category> findByName(String name);

    /**
     * Checks if a category exists with the specified slug.
     *
     * @param slug the category slug
     * @return true if exists, false otherwise
     */
    boolean existsBySlug(String slug);

    /**
     * Checks if a category exists with the specified name.
     *
     * @param name the category name
     * @return true if exists, false otherwise
     */
    boolean existsByName(String name);
}
