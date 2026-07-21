package org.example.aitravelplanner_v01.service;

/**
 * Service interface specifying contract for client IP rate limiting.
 */
public interface RateLimitService {

    /**
     * Checks whether a request from a client IP address to a target path is allowed.
     *
     * @param clientIp   the client IP address
     * @param requestPath the requested URI path
     * @return true if token is consumed and request is permitted, false if rate limit exceeded
     */
    boolean tryConsume(String clientIp, String requestPath);
}
