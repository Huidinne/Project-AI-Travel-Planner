package org.example.aitravelplanner_v01.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;

import java.lang.reflect.Method;

/**
 * Custom exception handler for capturing and logging uncaught exceptions
 * thrown from asynchronous (@Async) void method executions.
 */
@Slf4j
public class CustomAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... params) {
        log.error("Async Uncaught Exception thrown from method: {}.{}",
                method.getDeclaringClass().getSimpleName(), method.getName());
        log.error("Exception Message: {}", throwable.getMessage());
        for (int i = 0; i < params.length; i++) {
            log.error(" Parameter [{}] type: {}", i, params[i] != null ? params[i].getClass().getSimpleName() : "null");
        }
        log.error("Stack trace: ", throwable);
    }
}
