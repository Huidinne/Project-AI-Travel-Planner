package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when validation or refresh tokens are expired.
 */
public class TokenExpiredException extends BaseException {

    /**
     * Constructs the exception mapping.
     *
     * @param message the token expiration details
     */
    public TokenExpiredException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
