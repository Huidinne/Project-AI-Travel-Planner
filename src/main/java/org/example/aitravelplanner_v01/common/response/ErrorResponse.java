package org.example.aitravelplanner_v01.common.response;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized API error response payload returned on application failures.
 * Employs Lombok {@link Value} to guarantee immutability and {@link Builder} for creation.
 */
@Value
@Builder
public class ErrorResponse {

    int status;
    String error;
    String message;
    String path;
    @Builder.Default
    LocalDateTime timestamp = LocalDateTime.now();
    List<ValidationError> validationErrors;

    /**
     * Nested data structure representing field-level input validation failures.
     */
    @Value
    @Builder
    public static class ValidationError {
        String field;
        String message;
    }
}
