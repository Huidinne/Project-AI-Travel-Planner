package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateRecommendationHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.RecommendationHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface specifying business logic for recording and viewing AI recommendation history.
 */
public interface RecommendationHistoryService {

    /**
     * Records a new AI recommendation generation log entry.
     *
     * @param request creation parameters
     * @return history response record
     */
    RecommendationHistoryResponse recordHistory(CreateRecommendationHistoryRequest request);

    /**
     * Retrieves paginated AI recommendation history logs for the authenticated user.
     *
     * @param pageable pagination parameters
     * @return page of history response records
     */
    Page<RecommendationHistoryResponse> getUserHistory(Pageable pageable);

    /**
     * Retrieves details of a specific AI recommendation history entry by ID.
     *
     * @param historyId history entry ID
     * @return history response record
     */
    RecommendationHistoryResponse getHistoryById(Long historyId);

    /**
     * Deletes an AI recommendation history entry belonging to the authenticated user.
     *
     * @param historyId history entry ID
     */
    void deleteHistory(Long historyId);
}
