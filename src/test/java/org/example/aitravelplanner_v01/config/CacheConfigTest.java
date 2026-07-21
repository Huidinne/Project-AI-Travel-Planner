package org.example.aitravelplanner_v01.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class CacheConfigTest {

    @Autowired
    private CacheManager cacheManager;

    @Test
    @DisplayName("CacheManager bean should be present and contain all configured cache regions")
    void cacheManager_ShouldContainAllConfiguredCaches() {
        assertNotNull(cacheManager, "CacheManager bean should be injected");

        assertNotNull(cacheManager.getCache(CacheConfig.CACHE_POPULAR_DESTINATIONS));
        assertNotNull(cacheManager.getCache(CacheConfig.CACHE_COUNTRIES));
        assertNotNull(cacheManager.getCache(CacheConfig.CACHE_CITIES));
        assertNotNull(cacheManager.getCache(CacheConfig.CACHE_CATEGORIES));
        assertNotNull(cacheManager.getCache(CacheConfig.CACHE_DESTINATION_DETAILS));
    }

    @Test
    @DisplayName("Cache operations should store and evict cached values correctly")
    void cacheOperations_StoreAndEvict() {
        var cache = cacheManager.getCache(CacheConfig.CACHE_COUNTRIES);
        assertNotNull(cache);

        cache.put("testKey", "testValue");
        assertEquals("testValue", cache.get("testKey", String.class));

        cache.evict("testKey");
        assertNull(cache.get("testKey"));
    }
}
