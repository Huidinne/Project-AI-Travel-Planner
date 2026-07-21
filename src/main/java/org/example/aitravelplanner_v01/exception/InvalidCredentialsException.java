package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when login authentication credentials verification fails.
 */
public class InvalidCredentialsException extends BaseException {

    /**
     * Constructs the exception mapping.
     *
     * @param message the authentication failure description
     */
    public InvalidCredentialsException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
