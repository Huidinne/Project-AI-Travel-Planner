package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.dto.request.CreateNotificationRequest;
import org.example.aitravelplanner_v01.dto.response.NotificationResponse;
import org.example.aitravelplanner_v01.entity.Notification;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.exception.UnauthorizedException;
import org.example.aitravelplanner_v01.mapper.NotificationMapper;
import org.example.aitravelplanner_v01.notification.dispatcher.PushNotificationDispatcher;
import org.example.aitravelplanner_v01.repository.NotificationRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link NotificationService} handling user system notifications and push dispatchers.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;
    private final List<PushNotificationDispatcher> pushDispatchers;

    @Override
    @Transactional
    public NotificationResponse createNotification(CreateNotificationRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));

        Notification notification = Notification.builder()
                .user(user)
                .title(request.title())
                .message(request.message())
                .type(request.type())
                .isRead(false)
                .actionUrl(request.actionUrl())
                .build();

        Notification savedNotification = notificationRepository.save(notification);

        // Dispatch to real-time / push channels
        for (PushNotificationDispatcher dispatcher : pushDispatchers) {
            try {
                dispatcher.dispatch(savedNotification);
            } catch (Exception e) {
                log.error("Failed to dispatch notification via channel {}: {}", dispatcher.getChannelName(), e.getMessage());
            }
        }

        return notificationMapper.toNotificationResponse(savedNotification);
    }

    @Override
    @Async("taskExecutor")
    @Transactional
    public void sendNotificationAsync(CreateNotificationRequest request) {
        createNotification(request);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(Boolean unreadOnly, Pageable pageable) {
        User currentUser = getCurrentAuthenticatedUser();

        Page<Notification> page = Boolean.TRUE.equals(unreadOnly)
                ? notificationRepository.findByUserIdAndIsRead(currentUser.getId(), false, pageable)
                : notificationRepository.findByUserId(currentUser.getId(), pageable);

        return page.map(notificationMapper::toNotificationResponse);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Notification notification = getNotificationAndVerifyOwner(notificationId);
        notification.setIsRead(true);
        Notification updatedNotification = notificationRepository.save(notification);
        return notificationMapper.toNotificationResponse(updatedNotification);
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = getCurrentAuthenticatedUser();
        notificationRepository.markAllAsReadByUserId(currentUser.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        User currentUser = getCurrentAuthenticatedUser();
        return notificationRepository.countByUserIdAndIsReadFalse(currentUser.getId());
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = getNotificationAndVerifyOwner(notificationId);
        notificationRepository.delete(notification);
    }

    private Notification getNotificationAndVerifyOwner(Long notificationId) {
        User currentUser = getCurrentAuthenticatedUser();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + notificationId));

        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to access or modify this notification");
        }
        return notification;
    }

    private User getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user profile not found for email: " + email));
    }
}
