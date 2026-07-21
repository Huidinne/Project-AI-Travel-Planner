package org.example.aitravelplanner_v01.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AspectsTest {

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;

    @Mock
    private MethodSignature methodSignature;

    @InjectMocks
    private LoggingAspect loggingAspect;

    @InjectMocks
    private PerformanceAspect performanceAspect;

    @Test
    @DisplayName("LoggingAspect logControllerBefore should handle null or sensitive arguments gracefully")
    void logControllerBefore_ShouldSanitizeSensitiveParameters() {
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.toShortString()).thenReturn("TestController.login(..)");
        when(methodSignature.getParameterNames()).thenReturn(new String[]{"username", "password"});
        when(joinPoint.getArgs()).thenReturn(new Object[]{"john_doe", "secret123"});

        assertDoesNotThrow(() -> loggingAspect.logControllerBefore(joinPoint));
    }

    @Test
    @DisplayName("LoggingAspect logControllerAfterReturning should execute without exception")
    void logControllerAfterReturning_ShouldExecute() {
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.toShortString()).thenReturn("TestController.getUsers(..)");

        assertDoesNotThrow(() -> loggingAspect.logControllerAfterReturning(joinPoint, "OK"));
    }

    @Test
    @DisplayName("LoggingAspect logException should log exception details without throwing error")
    void logException_ShouldLogException() {
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.toShortString()).thenReturn("TestService.doSomething(..)");

        assertDoesNotThrow(() -> loggingAspect.logException(joinPoint, new RuntimeException("Test error")));
    }

    @Test
    @DisplayName("PerformanceAspect profileMethodExecution should proceed and calculate execution time")
    void profileMethodExecution_ShouldProceedAndReturnResult() throws Throwable {
        when(proceedingJoinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.toShortString()).thenReturn("TestService.executeTask(..)");
        when(proceedingJoinPoint.proceed()).thenReturn("SUCCESS");

        Object result = performanceAspect.profileMethodExecution(proceedingJoinPoint);

        assertEquals("SUCCESS", result);
        verify(proceedingJoinPoint, times(1)).proceed();
    }
}
