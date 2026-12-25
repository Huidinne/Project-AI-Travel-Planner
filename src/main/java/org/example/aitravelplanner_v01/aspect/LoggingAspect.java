package org.example.aitravelplanner_v01.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.RecordComponent;
import java.time.temporal.Temporal;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Spring AOP Aspect providing centralized request/service entry logging, authenticated user tracking,
 * exception logging, and automatic sensitive data masking.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    private static final String MASK = "******";

    private static final Set<String> SENSITIVE_KEYWORDS = Set.of(
            "password", "oldpassword", "newpassword", "token", "secret", "accesstoken", "refreshtoken", "creditcard"
    );

    @Pointcut("within(org.example.aitravelplanner_v01.controller..*)")
    public void controllerPointcut() {}

    @Pointcut("within(org.example.aitravelplanner_v01.service..*)")
    public void servicePointcut() {}

    /**
     * Logs incoming HTTP Controller requests with request URL, method, authenticated user ID, and sanitized parameters.
     */
    @Before("controllerPointcut()")
    public void logControllerBefore(JoinPoint joinPoint) {
        HttpServletRequest request = getHttpServletRequest();
        String url = (request != null) ? request.getRequestURI() : "N/A";
        String httpMethod = (request != null) ? request.getMethod() : "N/A";
        String username = getCurrentAuthenticatedUsername();
        String methodName = joinPoint.getSignature().toShortString();
        String args = sanitizeArgs(joinPoint);

        log.info("[HTTP REQUEST] Method: {} | URL: {} | Controller: {} | User: {} | Args: {}",
                httpMethod, url, methodName, username, args);
    }

    /**
     * Logs successful Controller responses.
     */
    @AfterReturning(pointcut = "controllerPointcut()", returning = "result")
    public void logControllerAfterReturning(JoinPoint joinPoint, Object result) {
        HttpServletRequest request = getHttpServletRequest();
        String url = (request != null) ? request.getRequestURI() : "N/A";
        String methodName = joinPoint.getSignature().toShortString();

        log.info("[HTTP RESPONSE SUCCESS] URL: {} | Method: {}", url, methodName);
    }

    /**
     * Logs service method executions.
     */
    @Before("servicePointcut()")
    public void logServiceBefore(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        log.debug("[SERVICE EXECUTION START] Method: {}", methodName);
    }

    /**
     * Logs exceptions thrown from Controllers or Services.
     */
    @AfterThrowing(pointcut = "controllerPointcut() || servicePointcut()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        HttpServletRequest request = getHttpServletRequest();
        String url = (request != null) ? request.getRequestURI() : "N/A";
        String username = getCurrentAuthenticatedUsername();
        String methodName = joinPoint.getSignature().toShortString();

        log.error("[EXCEPTION THROWN] Method: {} | URL: {} | User: {} | Exception: {} | Message: {}",
                methodName, url, username, ex.getClass().getSimpleName(), ex.getMessage());
    }

    private HttpServletRequest getHttpServletRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return (attributes != null) ? attributes.getRequest() : null;
    }

    private String getCurrentAuthenticatedUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "ANONYMOUS";
    }

    private String sanitizeArgs(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "[]";
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();

        if (paramNames == null) {
            return Arrays.stream(args).map(this::describeValue).collect(Collectors.joining(", ", "[", "]"));
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(describeNamedValue(paramNames[i], args[i]));
        }
        sb.append("]");
        return sb.toString();
    }

    private String describeNamedValue(String name, Object value) {
        return name + "=" + (isSensitiveParam(name) ? MASK : describeValue(value));
    }

    /**
     * Describes a value for logging. Request DTOs are records, so their components are masked one by one.
     * Any other complex object is logged by type only, because its toString() may expose sensitive fields.
     */
    private String describeValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Record) {
            return Arrays.stream(value.getClass().getRecordComponents())
                    .map(component -> describeNamedValue(component.getName(), readComponent(component, value)))
                    .collect(Collectors.joining(", ", value.getClass().getSimpleName() + "[", "]"));
        }
        if (value instanceof Collection<?> items) {
            return items.stream().map(this::describeValue).collect(Collectors.joining(", ", "[", "]"));
        }
        if (value instanceof CharSequence || value instanceof Number || value instanceof Boolean
                || value instanceof Enum<?> || value instanceof UUID || value instanceof Temporal) {
            return value.toString();
        }
        return "<" + value.getClass().getSimpleName() + ">";
    }

    private Object readComponent(RecordComponent component, Object target) {
        try {
            return component.getAccessor().invoke(target);
        } catch (ReflectiveOperationException ex) {
            return "<unreadable>";
        }
    }

    private boolean isSensitiveParam(String name) {
        if (name == null) return false;
        String lowerName = name.toLowerCase();
        return SENSITIVE_KEYWORDS.stream().anyMatch(lowerName::contains);
    }
}
