package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link Notification} database operations.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Retrieves paginated notifications for a user.
     *
     * @param userId   the user ID
     * @param pageable pagination parameters
     * @return page of notifications
     */
    Page<Notification> findByUserId(Long userId, Pageable pageable);

    /**
     * Retrieves paginated notifications filtered by read status for a user.
     *
     * @param userId   the user ID
     * @param isRead   read status filter
     * @param pageable pagination parameters
     * @return page of notifications
     */
    Page<Notification> findByUserIdAndIsRead(Long userId, Boolean isRead, Pageable pageable);

    /**
     * Counts unread notifications for a user.
     *
     * @param userId the user ID
     * @return count of unread notifications
     */
    long countByUserIdAndIsReadFalse(Long userId);

    /**
     * Marks all unread notifications for a user as read.
     *
     * @param userId the user ID
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId AND n.isRead = false")
    void markAllAsReadByUserId(@Param("userId") Long userId);

    /**
     * Deletes notifications created before a threshold date.
     *
     * @param threshold creation cutoff timestamp
     */
    void deleteByCreatedAtBefore(java.time.LocalDateTime threshold);
}
