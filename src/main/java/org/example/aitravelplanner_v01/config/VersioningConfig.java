package org.example.aitravelplanner_v01.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration class establishing URI path-based API Versioning conventions (/api/v1/..., /api/v2/...)
 * and GroupedOpenApi documentation beans for Swagger UI.
 */
@Configuration
public class VersioningConfig implements WebMvcConfigurer {

    public static final String V1_API_PATH = "/api/v1/**";
    public static final String V2_API_PATH = "/api/v2/**";

    /**
     * Configures Swagger GroupedOpenApi documentation for Version 1 (/api/v1/**) APIs.
     *
     * @return GroupedOpenApi bean for v1
     */
    @Bean
    public GroupedOpenApi v1ApiGroup() {
        return GroupedOpenApi.builder()
                .group("v1")
                .pathsToMatch(V1_API_PATH)
                .build();
    }

    /**
     * Configures Swagger GroupedOpenApi documentation for future Version 2 (/api/v2/**) APIs.
     *
     * @return GroupedOpenApi bean for v2
     */
    @Bean
    public GroupedOpenApi v2ApiGroup() {
        return GroupedOpenApi.builder()
                .group("v2")
                .pathsToMatch(V2_API_PATH)
                .build();
    }
}
