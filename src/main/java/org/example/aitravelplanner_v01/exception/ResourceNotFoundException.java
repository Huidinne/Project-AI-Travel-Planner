package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when requested entities cannot be resolved from database references.
 */
public class ResourceNotFoundException extends BaseException {

    /**
     * Constructs the exception mapping.
     *
     * @param message the target entity missing details
     */
    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
