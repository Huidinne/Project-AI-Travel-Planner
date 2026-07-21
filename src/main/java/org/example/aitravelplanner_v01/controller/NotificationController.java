package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.NotificationResponse;
import org.example.aitravelplanner_v01.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing API endpoints for user system notifications.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification Module", description = "Endpoints for retrieving, marking, and managing user notifications & alerts")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get user notifications", description = "Retrieves a paginated list of notifications for the authenticated user")
    public ApiResponse<Page<NotificationResponse>> getUserNotifications(
            @Parameter(description = "Set to true to filter unread notifications only")
            @RequestParam(required = false, defaultValue = "false") Boolean unreadOnly,

            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<NotificationResponse> notifications = notificationService.getUserNotifications(unreadOnly, pageable);
        return ApiResponse.success(notifications, "Notifications retrieved successfully", "/api/v1/notifications");
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count", description = "Returns total number of unread notifications for the authenticated user")
    public ApiResponse<Long> getUnreadCount() {
        long count = notificationService.getUnreadCount();
        return ApiResponse.success(count, "Unread count retrieved", "/api/v1/notifications/unread-count");
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark notification as read", description = "Marks a specific notification as read")
    public ApiResponse<NotificationResponse> markAsRead(@PathVariable Long id) {
        NotificationResponse response = notificationService.markAsRead(id);
        return ApiResponse.success(response, "Notification marked as read", "/api/v1/notifications/" + id + "/read");
    }

    @PutMapping("/read-all")
    @Operation(summary = "Mark all notifications as read", description = "Marks all unread notifications as read for the authenticated user")
    public ApiResponse<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return ApiResponse.success(null, "All notifications marked as read", "/api/v1/notifications/read-all");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete notification", description = "Deletes a notification belonging to the authenticated user")
    public ApiResponse<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ApiResponse.success(null, "Notification deleted successfully", "/api/v1/notifications/" + id);
    }
}
