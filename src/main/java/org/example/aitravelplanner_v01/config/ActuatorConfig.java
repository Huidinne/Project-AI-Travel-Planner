package org.example.aitravelplanner_v01.config;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class customizing Micrometer MeterRegistry tags for Prometheus export
 * and seamless future Grafana dashboard integration.
 */
@Configuration
public class ActuatorConfig {

    /**
     * Customizes common tags appended to all Micrometer metrics exported to Prometheus.
     *
     * @return MeterRegistryCustomizer bean
     */
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config().commonTags("application", "AI-Travel-Planner");
    }
}
