package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.common.enums.NotificationType;
import org.example.aitravelplanner_v01.entity.Notification;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.repository.NotificationRepository;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotificationIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private Notification notification1;

    @BeforeEach
    void setUp() {
        notificationRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = roleRepository.save(Role.builder().name("ROLE_USER").description("User").build());

        testUser = userRepository.save(User.builder()
                .firstName("Emma")
                .lastName("Watson")
                .email("emma@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(Set.of(role))
                .isActive(true)
                .build());

        notification1 = notificationRepository.save(Notification.builder()
                .user(testUser)
                .title("Trip Reminder")
                .message("Your trip to Paris is in 3 days!")
                .type(NotificationType.TRIP_REMINDER)
                .isRead(false)
                .build());

        notificationRepository.save(Notification.builder()
                .user(testUser)
                .title("AI Recommendation Ready")
                .message("Your AI itinerary is ready!")
                .type(NotificationType.AI_RECOMMENDATION_READY)
                .isRead(false)
                .build());
    }

    @Test
    @DisplayName("GET /api/v1/notifications should return user notifications list")
    @WithMockUser(username = "emma@example.com")
    void getUserNotifications_Success() throws Exception {
        mockMvc.perform(get("/api/v1/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(2));
    }

    @Test
    @DisplayName("GET /api/v1/notifications/unread-count should return count of unread items")
    @WithMockUser(username = "emma@example.com")
    void getUnreadCount_Success() throws Exception {
        mockMvc.perform(get("/api/v1/notifications/unread-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(2));
    }

    @Test
    @DisplayName("PUT /api/v1/notifications/{id}/read should mark notification as read in DB")
    @WithMockUser(username = "emma@example.com")
    void markAsRead_Success_UpdatesDB() throws Exception {
        mockMvc.perform(put("/api/v1/notifications/" + notification1.getId() + "/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isRead").value(true));

        Notification updated = notificationRepository.findById(notification1.getId()).orElseThrow();
        assertTrue(updated.getIsRead());
    }

    @Test
    @DisplayName("PUT /api/v1/notifications/read-all should mark all user notifications as read in DB")
    @WithMockUser(username = "emma@example.com")
    void markAllAsRead_Success() throws Exception {
        mockMvc.perform(put("/api/v1/notifications/read-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(testUser.getId());
        assertEquals(0, unreadCount);
    }

    @Test
    @DisplayName("DELETE /api/v1/notifications/{id} should remove notification from DB")
    @WithMockUser(username = "emma@example.com")
    void deleteNotification_Success_RemovesFromDB() throws Exception {
        mockMvc.perform(delete("/api/v1/notifications/" + notification1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertFalse(notificationRepository.existsById(notification1.getId()));
    }
}
