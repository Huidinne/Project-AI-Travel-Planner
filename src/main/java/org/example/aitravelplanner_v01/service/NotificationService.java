package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateNotificationRequest;
import org.example.aitravelplanner_v01.dto.response.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface specifying business logic for user notifications and alerts.
 */
public interface NotificationService {

    /**
     * Creates and dispatches a system notification to a target user.
     *
     * @param request creation parameters
     * @return notification response record
     */
    NotificationResponse createNotification(CreateNotificationRequest request);

    /**
     * Asynchronously creates and dispatches a system notification to a target user in background thread pool.
     *
     * @param request creation parameters
     */
    void sendNotificationAsync(CreateNotificationRequest request);

    /**
     * Retrieves paginated notifications for the authenticated user.
     *
     * @param unreadOnly optional filter for unread notifications only
     * @param pageable   pagination parameters
     * @return page of notification responses
     */
    Page<NotificationResponse> getUserNotifications(Boolean unreadOnly, Pageable pageable);

    /**
     * Marks a notification as read.
     *
     * @param notificationId the notification ID
     * @return updated notification response record
     */
    NotificationResponse markAsRead(Long notificationId);

    /**
     * Marks all unread notifications as read for the authenticated user.
     */
    void markAllAsRead();

    /**
     * Gets total number of unread notifications for the authenticated user.
     *
     * @return count of unread notifications
     */
    long getUnreadCount();

    /**
     * Deletes a notification belonging to the authenticated user.
     *
     * @param notificationId the notification ID
     */
    void deleteNotification(Long notificationId);
}
