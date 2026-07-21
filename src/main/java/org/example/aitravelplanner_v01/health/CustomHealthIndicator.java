package org.example.aitravelplanner_v01.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * Custom Spring Boot HealthIndicator providing application runtime metrics,
 * memory consumption, disk space status, and active thread counts.
 */
@Component
public class CustomHealthIndicator implements HealthIndicator {

    private static final long MIN_USABLE_DISK_SPACE_BYTES = 10 * 1024 * 1024; // 10 MB

    @Override
    public Health health() {
        long freeMemory = Runtime.getRuntime().freeMemory();
        long totalMemory = Runtime.getRuntime().totalMemory();
        long maxMemory = Runtime.getRuntime().maxMemory();
        long usableDiskSpace = new File(".").getUsableSpace();

        boolean isHealthy = usableDiskSpace >= MIN_USABLE_DISK_SPACE_BYTES;

        if (isHealthy) {
            return Health.up()
                    .withDetail("storageStatus", "OK")
                    .withDetail("usableDiskSpaceBytes", usableDiskSpace)
                    .withDetail("freeMemoryBytes", freeMemory)
                    .withDetail("totalMemoryBytes", totalMemory)
                    .withDetail("maxMemoryBytes", maxMemory)
                    .withDetail("activeThreads", Thread.activeCount())
                    .build();
        } else {
            return Health.down()
                    .withDetail("storageStatus", "CRITICAL_LOW_DISK_SPACE")
                    .withDetail("usableDiskSpaceBytes", usableDiskSpace)
                    .withDetail("minRequiredDiskSpaceBytes", MIN_USABLE_DISK_SPACE_BYTES)
                    .build();
        }
    }
}
