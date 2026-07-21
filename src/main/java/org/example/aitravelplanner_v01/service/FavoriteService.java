package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface specifying business logic for user favorite destination bookmarks.
 */
public interface FavoriteService {

    /**
     * Adds a catalog destination to the authenticated user's favorites list.
     *
     * @param destinationId the destination ID
     */
    void addFavorite(Long destinationId);

    /**
     * Removes a catalog destination from the authenticated user's favorites list.
     *
     * @param destinationId the destination ID
     */
    void removeFavorite(Long destinationId);

    /**
     * Retrieves paginated list of favorited destinations for the authenticated user.
     *
     * @param pageable pagination parameters
     * @return page of destination summary cards
     */
    Page<DestinationSummaryResponse> getUserFavorites(Pageable pageable);

    /**
     * Checks whether a destination is favorited by the authenticated user.
     *
     * @param destinationId the destination ID
     * @return true if favorited, false otherwise
     */
    boolean isFavorite(Long destinationId);
}
