package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when suspended accounts try to initialize sessions.
 */
public class UserSuspendedException extends BaseException {

    /**
     * Constructs the exception mapping.
     *
     * @param message the suspended account authentication details
     */
    public UserSuspendedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
