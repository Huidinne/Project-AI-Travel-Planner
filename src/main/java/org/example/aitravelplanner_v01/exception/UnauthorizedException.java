package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when an authenticated user attempts an operation without required permissions or ownership.
 */
public class UnauthorizedException extends BaseException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
