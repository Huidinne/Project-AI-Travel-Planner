package org.example.aitravelplanner_v01.scheduler;

import org.example.aitravelplanner_v01.repository.NotificationRepository;
import org.example.aitravelplanner_v01.repository.PasswordResetTokenRepository;
import org.example.aitravelplanner_v01.repository.RecommendationHistoryRepository;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduledJobsTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private RecommendationHistoryRepository recommendationHistoryRepository;

    @InjectMocks
    private ScheduledJobs scheduledJobs;

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("deleteExpiredRefreshTokens should invoke repository deleteByExpiryDateBefore")
    void deleteExpiredRefreshTokens_ShouldInvokeRepository() {
        scheduledJobs.deleteExpiredRefreshTokens();
        verify(refreshTokenRepository, times(1)).deleteByExpiryDateBefore(any(Instant.class));
    }

    @Test
    @DisplayName("deleteExpiredPasswordResetTokens should invoke repository deleteByExpiryDateBefore")
    void deleteExpiredPasswordResetTokens_ShouldInvokeRepository() {
        scheduledJobs.deleteExpiredPasswordResetTokens();
        verify(passwordResetTokenRepository, times(1)).deleteByExpiryDateBefore(any(Instant.class));
    }

    @Test
    @DisplayName("archiveOldNotifications should invoke repository deleteByCreatedAtBefore")
    void archiveOldNotifications_ShouldInvokeRepository() {
        scheduledJobs.archiveOldNotifications();
        verify(notificationRepository, times(1)).deleteByCreatedAtBefore(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("cleanTemporaryUploadedFiles should execute without throwing exception")
    void cleanTemporaryUploadedFiles_ShouldExecuteWithoutException() {
        scheduledJobs.cleanTemporaryUploadedFiles();
    }

    @Test
    @DisplayName("generateRecommendationStatistics should invoke repository count")
    void generateRecommendationStatistics_ShouldInvokeRepository() {
        when(recommendationHistoryRepository.count()).thenReturn(42L);

        scheduledJobs.generateRecommendationStatistics();

        verify(recommendationHistoryRepository, times(1)).count();
    }
}
