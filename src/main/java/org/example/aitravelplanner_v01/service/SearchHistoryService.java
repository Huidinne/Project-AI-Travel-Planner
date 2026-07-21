package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateSearchHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.FrequentSearchResponse;
import org.example.aitravelplanner_v01.dto.response.SearchHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface specifying business logic for recording and querying user search history.
 */
public interface SearchHistoryService {

    /**
     * Records a new user search query log entry.
     *
     * @param request creation parameters
     * @return search history response record
     */
    SearchHistoryResponse recordSearch(CreateSearchHistoryRequest request);

    /**
     * Retrieves paginated recent search history records for the authenticated user.
     *
     * @param pageable pagination parameters
     * @return page of search history response records
     */
    Page<SearchHistoryResponse> getRecentSearches(Pageable pageable);

    /**
     * Retrieves top most frequent search terms for the authenticated user.
     *
     * @param limit top N limit count
     * @return list of frequent search statistics
     */
    List<FrequentSearchResponse> getMostFrequentSearches(int limit);

    /**
     * Deletes a specific search history entry belonging to the authenticated user.
     *
     * @param historyId search history ID
     */
    void deleteSearch(Long historyId);

    /**
     * Clears all search history records for the authenticated user.
     */
    void clearSearchHistory();
}
