package org.example.aitravelplanner_v01.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.repository.NotificationRepository;
import org.example.aitravelplanner_v01.repository.PasswordResetTokenRepository;
import org.example.aitravelplanner_v01.repository.RecommendationHistoryRepository;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * Component encapsulating all scheduled background maintenance jobs in the application.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledJobs {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final NotificationRepository notificationRepository;
    private final RecommendationHistoryRepository recommendationHistoryRepository;

    @Value("${app.scheduling.temp-dir-path:uploads/tmp}")
    private String tempDirPath;

    /**
     * Periodically deletes expired and revoked refresh tokens from the database.
     */
    @Scheduled(cron = "${app.scheduling.delete-expired-refresh-tokens-cron:0 0 2 * * ?}")
    @Transactional
    public void deleteExpiredRefreshTokens() {
        log.info("Starting scheduled job: Delete expired refresh tokens");
        try {
            refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());
            log.info("Finished scheduled job: Expired refresh tokens cleaned successfully");
        } catch (Exception e) {
            log.error("Error executing scheduled job 'deleteExpiredRefreshTokens': {}", e.getMessage(), e);
        }
    }

    /**
     * Periodically deletes expired password reset tokens.
     */
    @Scheduled(cron = "${app.scheduling.delete-expired-password-reset-tokens-cron:0 0 3 * * ?}")
    @Transactional
    public void deleteExpiredPasswordResetTokens() {
        log.info("Starting scheduled job: Delete expired password reset tokens");
        try {
            passwordResetTokenRepository.deleteByExpiryDateBefore(Instant.now());
            log.info("Finished scheduled job: Expired password reset tokens cleaned successfully");
        } catch (Exception e) {
            log.error("Error executing scheduled job 'deleteExpiredPasswordResetTokens': {}", e.getMessage(), e);
        }
    }

    /**
     * Periodically archives/deletes old notifications older than 30 days.
     */
    @Scheduled(cron = "${app.scheduling.archive-old-notifications-cron:0 0 4 * * ?}")
    @Transactional
    public void archiveOldNotifications() {
        log.info("Starting scheduled job: Archive old notifications");
        try {
            LocalDateTime threshold = LocalDateTime.now().minusDays(30);
            notificationRepository.deleteByCreatedAtBefore(threshold);
            log.info("Finished scheduled job: Old notifications older than {} archived successfully", threshold);
        } catch (Exception e) {
            log.error("Error executing scheduled job 'archiveOldNotifications': {}", e.getMessage(), e);
        }
    }

    /**
     * Periodically cleans up temporary uploaded files.
     */
    @Scheduled(cron = "${app.scheduling.clean-temp-files-cron:0 0 5 * * ?}")
    public void cleanTemporaryUploadedFiles() {
        log.info("Starting scheduled job: Clean temporary uploaded files from directory {}", tempDirPath);
        try {
            File folder = new File(tempDirPath);
            if (folder.exists() && folder.isDirectory()) {
                File[] files = folder.listFiles();
                if (files != null) {
                    int deletedCount = 0;
                    for (File file : files) {
                        if (file.isFile() && file.delete()) {
                            deletedCount++;
                        }
                    }
                    log.info("Finished scheduled job: Cleaned {} temporary files", deletedCount);
                }
            } else {
                log.info("Temp directory {} does not exist or is empty. Skipping cleanup.", tempDirPath);
            }
        } catch (Exception e) {
            log.error("Error executing scheduled job 'cleanTemporaryUploadedFiles': {}", e.getMessage(), e);
        }
    }

    /**
     * Periodically generates AI recommendation usage statistics.
     */
    @Scheduled(cron = "${app.scheduling.recommendation-stats-cron:0 0 * * * ?}")
    @Transactional(readOnly = true)
    public void generateRecommendationStatistics() {
        log.info("Starting scheduled job: Generate recommendation statistics");
        try {
            long totalRecommendations = recommendationHistoryRepository.count();
            log.info("Finished scheduled job: Total recommendation history records stored in system: {}", totalRecommendations);
        } catch (Exception e) {
            log.error("Error executing scheduled job 'generateRecommendationStatistics': {}", e.getMessage(), e);
        }
    }
}
