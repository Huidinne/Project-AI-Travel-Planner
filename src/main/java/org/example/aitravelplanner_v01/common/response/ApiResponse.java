package org.example.aitravelplanner_v01.common.response;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * Standardized generic API response wrapper for all REST API endpoints.
 * Employs Lombok {@link Value} to guarantee immutability and {@link Builder} for creation.
 *
 * @param <T> the type of the response payload
 */
@Value
@Builder
public class ApiResponse<T> {

    boolean success;
    int status;
    String message;
    T data;
    @Builder.Default
    LocalDateTime timestamp = LocalDateTime.now();
    String path;

    /**
     * Helper factory method to create a successful API response with data.
     *
     * @param data    the payload data
     * @param message the success message description
     * @param path    the requested endpoint path
     * @param <T>     the type of the payload data
     * @return a successful ApiResponse instance
     */
    public static <T> ApiResponse<T> success(T data, String message, String path) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(200)
                .message(message)
                .data(data)
                .path(path)
                .build();
    }

    /**
     * Helper factory method to create an error API response.
     *
     * @param status  the HTTP status code
     * @param message the error message description
     * @param path    the requested endpoint path
     * @param <T>     the type of the payload data
     * @return an error ApiResponse instance
     */
    public static <T> ApiResponse<T> error(int status, String message, String path) {
        return ApiResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .path(path)
                .build();
    }
}
