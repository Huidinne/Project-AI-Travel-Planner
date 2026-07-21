package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.service.RateLimitService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provider-independent Token Bucket implementation of {@link RateLimitService}
 * supporting route-specific capacity limits and configurable refill intervals.
 */
@Service
public class RateLimitServiceImpl implements RateLimitService {

    @Value("${app.ratelimit.enabled:true}")
    private boolean enabled;

    @Value("${app.ratelimit.default-capacity:100}")
    private int defaultCapacity;

    @Value("${app.ratelimit.auth-capacity:20}")
    private int authCapacity;

    @Value("${app.ratelimit.ai-capacity:10}")
    private int aiCapacity;

    @Value("${app.ratelimit.password-reset-capacity:5}")
    private int passwordResetCapacity;

    @Value("${app.ratelimit.refill-duration-seconds:60}")
    private long refillDurationSeconds;

    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    @Override
    public boolean tryConsume(String clientIp, String requestPath) {
        if (!enabled) {
            return true;
        }

        String routeGroup = resolveRouteGroup(requestPath);
        int capacity = resolveCapacity(routeGroup);
        String bucketKey = clientIp + ":" + routeGroup;

        TokenBucket bucket = buckets.computeIfAbsent(bucketKey, k -> new TokenBucket(capacity, refillDurationSeconds));
        return bucket.tryConsume();
    }

    private String resolveRouteGroup(String path) {
        if (path == null) {
            return "DEFAULT";
        }
        String lowerPath = path.toLowerCase();
        if (lowerPath.contains("/api/v1/auth/forgot-password") || lowerPath.contains("/api/v1/auth/reset-password")) {
            return "PASSWORD_RESET";
        }
        if (lowerPath.contains("/api/v1/auth/")) {
            return "AUTH";
        }
        if (lowerPath.contains("/api/v1/recommendations") || lowerPath.contains("/api/v1/ai/")) {
            return "AI";
        }
        return "DEFAULT";
    }

    private int resolveCapacity(String routeGroup) {
        return switch (routeGroup) {
            case "PASSWORD_RESET" -> passwordResetCapacity;
            case "AUTH" -> authCapacity;
            case "AI" -> aiCapacity;
            default -> defaultCapacity;
        };
    }

    /**
     * Thread-safe Token Bucket algorithm implementation.
     */
    private static class TokenBucket {
        private final int capacity;
        private final long refillDurationNanos;
        private double tokens;
        private long lastRefillNanos;

        public TokenBucket(int capacity, long refillDurationSeconds) {
            this.capacity = capacity;
            this.refillDurationNanos = refillDurationSeconds * 1_000_000_000L;
            this.tokens = capacity;
            this.lastRefillNanos = System.nanoTime();
        }

        public synchronized boolean tryConsume() {
            refill();
            if (tokens >= 1.0) {
                tokens -= 1.0;
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.nanoTime();
            long elapsed = now - lastRefillNanos;
            if (elapsed > 0) {
                double newTokens = (double) elapsed / refillDurationNanos * capacity;
                tokens = Math.min(capacity, tokens + newTokens);
                lastRefillNanos = now;
            }
        }
    }
}
