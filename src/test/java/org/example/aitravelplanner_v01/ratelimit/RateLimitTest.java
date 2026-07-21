package org.example.aitravelplanner_v01.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.aitravelplanner_v01.security.filter.RateLimitFilter;
import org.example.aitravelplanner_v01.service.RateLimitService;
import org.example.aitravelplanner_v01.service.impl.RateLimitServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private RateLimitService mockRateLimitService;

    private RateLimitServiceImpl rateLimitService;
    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitServiceImpl();
        ReflectionTestUtils.setField(rateLimitService, "enabled", true);
        ReflectionTestUtils.setField(rateLimitService, "defaultCapacity", 100);
        ReflectionTestUtils.setField(rateLimitService, "authCapacity", 5);
        ReflectionTestUtils.setField(rateLimitService, "aiCapacity", 3);
        ReflectionTestUtils.setField(rateLimitService, "passwordResetCapacity", 2);
        ReflectionTestUtils.setField(rateLimitService, "refillDurationSeconds", 60L);

        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        rateLimitFilter = new RateLimitFilter(mockRateLimitService, objectMapper);
    }

    @Test
    @DisplayName("RateLimitServiceImpl should enforce capacity limit per route group")
    void rateLimitServiceImpl_ShouldEnforceCapacityLimits() {
        String clientIp = "192.168.1.100";
        String path = "/api/v1/auth/reset-password";

        // Capacity is 2
        assertTrue(rateLimitService.tryConsume(clientIp, path));
        assertTrue(rateLimitService.tryConsume(clientIp, path));

        // 3rd attempt should be rejected
        assertFalse(rateLimitService.tryConsume(clientIp, path));
    }

    @Test
    @DisplayName("RateLimitFilter should proceed filter chain when under rate limit")
    void rateLimitFilter_ShouldProceedWhenAllowed() throws Exception {
        when(request.getHeader("X-Forwarded-For")).thenReturn("10.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/v1/destinations");
        when(mockRateLimitService.tryConsume("10.0.0.1", "/api/v1/destinations")).thenReturn(true);

        rateLimitFilter.doFilter(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    @DisplayName("RateLimitFilter should write HTTP 429 response when rate limit exceeded")
    void rateLimitFilter_ShouldReturn429WhenExceeded() throws Exception {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);

        when(request.getHeader("X-Forwarded-For")).thenReturn("10.0.0.1");
        when(request.getRequestURI()).thenReturn("/api/v1/auth/login");
        when(mockRateLimitService.tryConsume("10.0.0.1", "/api/v1/auth/login")).thenReturn(false);
        when(response.getWriter()).thenReturn(printWriter);

        rateLimitFilter.doFilter(request, response, filterChain);

        verify(response, times(1)).setStatus(429);
        verify(filterChain, never()).doFilter(request, response);
        assertTrue(stringWriter.toString().contains("429"));
        assertTrue(stringWriter.toString().contains("Rate limit exceeded"));
    }
}
