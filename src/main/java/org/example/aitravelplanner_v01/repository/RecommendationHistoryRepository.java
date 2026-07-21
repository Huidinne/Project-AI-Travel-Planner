package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.RecommendationHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link RecommendationHistory} database operations.
 */
@Repository
public interface RecommendationHistoryRepository extends JpaRepository<RecommendationHistory, Long> {

    /**
     * Retrieves paginated recommendation generation history for a user.
     *
     * @param userId   the user ID
     * @param pageable pagination parameters
     * @return page of history records
     */
    Page<RecommendationHistory> findByUserId(Long userId, Pageable pageable);

    /**
     * Finds a history record by ID and user ID for ownership security.
     *
     * @param id     history record ID
     * @param userId user ID
     * @return an {@link Optional} containing the record if present
     */
    Optional<RecommendationHistory> findByIdAndUserId(Long id, Long userId);
}
