package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.health.CustomHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;

/**
 * Controller exposing lightweight custom application health status endpoints.
 */
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Tag(name = "System Health", description = "Endpoints for checking application health and runtime status")
public class HealthController {

    private final CustomHealthIndicator customHealthIndicator;

    /**
     * Checks custom health status and returns system metrics wrapped in ApiResponse.
     *
     * @return ResponseEntity with ApiResponse containing health data
     */
    @GetMapping
    @Operation(summary = "Check Application Health", description = "Returns system health, memory, disk space, and JVM uptime")
    public ResponseEntity<ApiResponse<HealthStatusResponse>> checkHealth() {
        Health health = customHealthIndicator.health();
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();

        HealthStatusResponse response = new HealthStatusResponse(
                health.getStatus().getCode(),
                uptimeMs,
                health.getDetails()
        );

        return ResponseEntity.ok(ApiResponse.success(response, "Application is running healthy", "/api/v1/health"));
    }

    /**
     * Record representing detailed system health status.
     */
    public record HealthStatusResponse(
            String status,
            long uptimeMs,
            java.util.Map<String, Object> details
    ) {}
}
