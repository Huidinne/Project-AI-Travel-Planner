package org.example.aitravelplanner_v01.config;

import org.example.aitravelplanner_v01.exception.CustomAsyncExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ActiveProfiles;

import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AsyncConfigTest {

    @Autowired
    @Qualifier("taskExecutor")
    private Executor taskExecutor;

    @Autowired
    private AsyncConfig asyncConfig;

    @Test
    @DisplayName("ThreadPoolTaskExecutor bean should be configured with custom properties")
    void taskExecutor_ShouldBeConfiguredWithCustomProperties() {
        assertNotNull(taskExecutor);
        assertInstanceOf(ThreadPoolTaskExecutor.class, taskExecutor);

        ThreadPoolTaskExecutor threadPoolTaskExecutor = (ThreadPoolTaskExecutor) taskExecutor;
        assertTrue(threadPoolTaskExecutor.getCorePoolSize() > 0);
        assertTrue(threadPoolTaskExecutor.getMaxPoolSize() >= threadPoolTaskExecutor.getCorePoolSize());
        assertTrue(threadPoolTaskExecutor.getThreadNamePrefix().startsWith("Async-Executor-"));
    }

    @Test
    @DisplayName("AsyncUncaughtExceptionHandler should return instance of CustomAsyncExceptionHandler")
    void getAsyncUncaughtExceptionHandler_ReturnsCustomHandler() {
        AsyncUncaughtExceptionHandler handler = asyncConfig.getAsyncUncaughtExceptionHandler();
        assertNotNull(handler);
        assertInstanceOf(CustomAsyncExceptionHandler.class, handler);
    }
}
