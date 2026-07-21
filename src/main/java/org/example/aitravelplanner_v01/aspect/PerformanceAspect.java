package org.example.aitravelplanner_v01.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Spring AOP Aspect for monitoring execution performance and logging execution duration.
 */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Value("${app.aspect.slow-execution-threshold-ms:1000}")
    private long slowExecutionThresholdMs;

    @Pointcut("within(org.example.aitravelplanner_v01.controller..*) || within(org.example.aitravelplanner_v01.service..*)")
    public void monitoredMethodsPointcut() {}

    /**
     * Intercepts method executions to calculate execution time and log warnings if execution exceeds the threshold.
     */
    @Around("monitoredMethodsPointcut()")
    public Object profileMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            if (duration >= slowExecutionThresholdMs) {
                log.warn("[SLOW EXECUTION WARNING] Method {} executed in {} ms (Threshold: {} ms)",
                        methodName, duration, slowExecutionThresholdMs);
            } else {
                log.debug("[PERFORMANCE] Method {} executed in {} ms", methodName, duration);
            }
        }
    }
}
