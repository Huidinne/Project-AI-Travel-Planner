package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.common.enums.NotificationType;
import org.example.aitravelplanner_v01.dto.request.CreateNotificationRequest;
import org.example.aitravelplanner_v01.dto.response.NotificationResponse;
import org.example.aitravelplanner_v01.entity.Notification;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.mapper.NotificationMapper;
import org.example.aitravelplanner_v01.notification.dispatcher.PushNotificationDispatcher;
import org.example.aitravelplanner_v01.repository.NotificationRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private PushNotificationDispatcher dispatcher;

    private NotificationServiceImpl notificationService;

    private User user;
    private Notification notification;
    private NotificationResponse notificationResponse;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@example.com", "password")
        );

        user = User.builder().id(1L).email("user@example.com").build();
        notification = Notification.builder()
                .id(100L)
                .user(user)
                .title("Trip Reminder")
                .message("Your trip to Da Nang is tomorrow!")
                .type(NotificationType.TRIP_REMINDER)
                .isRead(false)
                .build();

        notificationResponse = new NotificationResponse(100L, 1L, "Trip Reminder", "Your trip to Da Nang is tomorrow!", NotificationType.TRIP_REMINDER, false, null, null);

        notificationService = new NotificationServiceImpl(notificationRepository, userRepository, notificationMapper, List.of(dispatcher));
    }

    @Test
    void createNotification_Success() {
        CreateNotificationRequest request = new CreateNotificationRequest(1L, "Trip Reminder", "Your trip to Da Nang is tomorrow!", NotificationType.TRIP_REMINDER, "/trips/1");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);
        when(notificationMapper.toNotificationResponse(notification)).thenReturn(notificationResponse);

        NotificationResponse result = notificationService.createNotification(request);

        assertNotNull(result);
        assertEquals("Trip Reminder", result.title());
        verify(dispatcher, times(1)).dispatch(notification);
    }

    @Test
    void getUserNotifications_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Notification> page = new PageImpl<>(List.of(notification), pageable, 1);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(notificationRepository.findByUserId(1L, pageable)).thenReturn(page);
        when(notificationMapper.toNotificationResponse(notification)).thenReturn(notificationResponse);

        Page<NotificationResponse> result = notificationService.getUserNotifications(false, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void markAsRead_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(notificationRepository.findById(100L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification)).thenReturn(notification);
        when(notificationMapper.toNotificationResponse(notification)).thenReturn(notificationResponse);

        NotificationResponse result = notificationService.markAsRead(100L);

        assertNotNull(result);
        verify(notificationRepository, times(1)).save(notification);
    }

    @Test
    void getUnreadCount_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(notificationRepository.countByUserIdAndIsReadFalse(1L)).thenReturn(5L);

        long count = notificationService.getUnreadCount();

        assertEquals(5L, count);
    }
}
