package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a user registration email already exists in the database.
 */
public class EmailAlreadyExistsException extends BaseException {

    /**
     * Constructs the exception with target details.
     *
     * @param message the registration duplicate email failure details
     */
    public EmailAlreadyExistsException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
