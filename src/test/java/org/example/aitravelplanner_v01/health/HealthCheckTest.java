package org.example.aitravelplanner_v01.health;

import org.example.aitravelplanner_v01.controller.HealthController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import static org.junit.jupiter.api.Assertions.*;

class HealthCheckTest {

    private final CustomHealthIndicator customHealthIndicator = new CustomHealthIndicator();

    @Test
    @DisplayName("CustomHealthIndicator should return UP status and populate details")
    void customHealthIndicator_ShouldReturnUpStatus() {
        Health health = customHealthIndicator.health();

        assertNotNull(health);
        assertEquals(Status.UP, health.getStatus());
        assertTrue(health.getDetails().containsKey("storageStatus"));
        assertTrue(health.getDetails().containsKey("usableDiskSpaceBytes"));
        assertTrue(health.getDetails().containsKey("freeMemoryBytes"));
    }

    @Test
    @DisplayName("HealthController should return 200 OK with success ApiResponse")
    void healthController_ShouldReturnSuccessResponse() {
        HealthController controller = new HealthController(customHealthIndicator);
        var responseEntity = controller.checkHealth();

        assertNotNull(responseEntity);
        assertEquals(200, responseEntity.getStatusCode().value());
        assertNotNull(responseEntity.getBody());
        assertTrue(responseEntity.getBody().isSuccess());
        assertEquals("UP", responseEntity.getBody().getData().status());
    }
}
