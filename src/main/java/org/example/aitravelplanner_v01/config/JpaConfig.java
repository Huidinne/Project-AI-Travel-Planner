package org.example.aitravelplanner_v01.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class enabling Spring Data JPA auditing.
 * Automatically populates created_at and updated_at audit properties.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
