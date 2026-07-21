package org.example.aitravelplanner_v01.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Spring Cache abstraction configuration class supporting multiple cache providers
 * (Redis default, Caffeine, and Simple fallback) with configurable TTL properties.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_POPULAR_DESTINATIONS = "popularDestinations";
    public static final String CACHE_COUNTRIES = "countries";
    public static final String CACHE_CITIES = "cities";
    public static final String CACHE_CATEGORIES = "categories";
    public static final String CACHE_DESTINATION_DETAILS = "destinationDetails";

    @Value("${app.cache.default-ttl-minutes:60}")
    private long defaultTtlMinutes;

    @Value("${app.cache.popular-destinations-ttl-minutes:30}")
    private long popularDestinationsTtlMinutes;

    @Value("${app.cache.countries-ttl-minutes:1440}")
    private long countriesTtlMinutes;

    @Value("${app.cache.cities-ttl-minutes:1440}")
    private long citiesTtlMinutes;

    @Value("${app.cache.categories-ttl-minutes:1440}")
    private long categoriesTtlMinutes;

    @Value("${app.cache.destination-details-ttl-minutes:60}")
    private long destinationDetailsTtlMinutes;

    /**
     * Primary Redis CacheManager bean when app.cache.provider is set to 'redis' (or default).
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "app.cache.provider", havingValue = "redis", matchIfMissing = true)
    public CacheManager redisCacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(defaultTtlMinutes))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        cacheConfigurations.put(CACHE_POPULAR_DESTINATIONS, defaultConfig.entryTtl(Duration.ofMinutes(popularDestinationsTtlMinutes)));
        cacheConfigurations.put(CACHE_COUNTRIES, defaultConfig.entryTtl(Duration.ofMinutes(countriesTtlMinutes)));
        cacheConfigurations.put(CACHE_CITIES, defaultConfig.entryTtl(Duration.ofMinutes(citiesTtlMinutes)));
        cacheConfigurations.put(CACHE_CATEGORIES, defaultConfig.entryTtl(Duration.ofMinutes(categoriesTtlMinutes)));
        cacheConfigurations.put(CACHE_DESTINATION_DETAILS, defaultConfig.entryTtl(Duration.ofMinutes(destinationDetailsTtlMinutes)));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }

    /**
     * Caffeine CacheManager bean when app.cache.provider is set to 'caffeine'.
     */
    @Bean
    @ConditionalOnProperty(name = "app.cache.provider", havingValue = "caffeine")
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                CACHE_POPULAR_DESTINATIONS, CACHE_COUNTRIES, CACHE_CITIES, CACHE_CATEGORIES, CACHE_DESTINATION_DETAILS
        );
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(defaultTtlMinutes, TimeUnit.MINUTES)
                .maximumSize(1000));
        return cacheManager;
    }

    /**
     * Simple in-memory CacheManager bean when app.cache.provider is set to 'simple'.
     */
    @Bean
    @ConditionalOnProperty(name = "app.cache.provider", havingValue = "simple")
    public CacheManager simpleCacheManager() {
        return new ConcurrentMapCacheManager(
                CACHE_POPULAR_DESTINATIONS, CACHE_COUNTRIES, CACHE_CITIES, CACHE_CATEGORIES, CACHE_DESTINATION_DETAILS
        );
    }
}
