package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Base abstract exception class for custom HTTP status-aware runtime exceptions.
 */
public abstract class BaseException extends RuntimeException {

    private final HttpStatus status;

    /**
     * Constructs the exception binding message and status details.
     *
     * @param message the failure reason description
     * @param status  the mapped HTTP status code
     */
    protected BaseException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    /**
     * Retrieves the HTTP status mapped to this exception.
     *
     * @return the HTTP status
     */
    public HttpStatus getStatus() {
        return status;
    }
}
