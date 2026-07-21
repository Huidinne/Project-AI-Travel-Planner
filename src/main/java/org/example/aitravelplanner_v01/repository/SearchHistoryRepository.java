package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.SearchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing {@link SearchHistory} database operations.
 */
@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    /**
     * Retrieves paginated search history for a user sorted by recent search time.
     *
     * @param userId   the user ID
     * @param pageable pagination parameters
     * @return page of search history records
     */
    Page<SearchHistory> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * Retrieves aggregated most frequent search terms for a user.
     *
     * @param userId   the user ID
     * @param pageable pagination limit
     * @return list of object arrays containing keyword and count
     */
    @Query("SELECT s.keyword AS searchTerm, COUNT(s) AS searchCount FROM SearchHistory s WHERE s.user.id = :userId AND s.keyword IS NOT NULL AND s.keyword != '' GROUP BY s.keyword ORDER BY COUNT(s) DESC")
    List<Object[]> findMostFrequentKeywordsByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * Clears all search history records for a user.
     *
     * @param userId the user ID
     */
    @Modifying
    @Query("DELETE FROM SearchHistory s WHERE s.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
