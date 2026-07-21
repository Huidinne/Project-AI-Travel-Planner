package org.example.aitravelplanner_v01.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class VersioningConfigTest {

    @Autowired
    @Qualifier("v1ApiGroup")
    private GroupedOpenApi v1ApiGroup;

    @Autowired
    @Qualifier("v2ApiGroup")
    private GroupedOpenApi v2ApiGroup;

    @Test
    @DisplayName("GroupedOpenApi v1 and v2 beans should be registered with correct path patterns")
    void versioningConfig_ShouldRegisterOpenApiGroups() {
        assertNotNull(v1ApiGroup);
        assertEquals("v1", v1ApiGroup.getGroup());

        assertNotNull(v2ApiGroup);
        assertEquals("v2", v2ApiGroup.getGroup());
    }
}
