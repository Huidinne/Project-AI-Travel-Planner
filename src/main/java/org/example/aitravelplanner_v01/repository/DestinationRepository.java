package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.dto.response.stats.PopularDestinationResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link Destination} database operations.
 * Extends {@link JpaSpecificationExecutor} to support dynamic multi-criteria search filtering.
 */
@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long>, JpaSpecificationExecutor<Destination> {

    @Query("SELECT new org.example.aitravelplanner_v01.dto.response.stats.PopularDestinationResponse(d.id, d.title, d.city.name, d.city.country.name, d.rating, COUNT(ta.id)) FROM Destination d LEFT JOIN TripActivity ta ON ta.destination.id = d.id GROUP BY d.id, d.title, d.city.name, d.city.country.name, d.rating ORDER BY COUNT(ta.id) DESC")
    List<PopularDestinationResponse> findMostPopularDestinations(Pageable pageable);

    /**
     * Finds a destination by its unique URL slug.
     *
     * @param slug the URL slug
     * @return an {@link Optional} containing the destination if found
     */
    Optional<Destination> findBySlug(String slug);

    /**
     * Checks if a destination exists with the specified URL slug.
     *
     * @param slug the URL slug
     * @return true if exists, false otherwise
     */
    boolean existsBySlug(String slug);

    /**
     * Retrieves paginated list of popular destinations.
     *
     * @param pageable pagination parameters
     * @return page of popular destinations
     */
    Page<Destination> findByIsPopularTrue(Pageable pageable);

    /**
     * Retrieves paginated list of featured/recommended destinations.
     *
     * @param pageable pagination parameters
     * @return page of recommended destinations
     */
    Page<Destination> findByIsFeaturedTrue(Pageable pageable);

    /**
     * Finds all destinations located within a specific city.
     *
     * @param cityId the parent city ID
     * @return list of matching destinations
     */
    List<Destination> findByCityId(Long cityId);
}
