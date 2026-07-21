package org.example.aitravelplanner_v01.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when validation or refresh tokens format signatures are corrupted or missing from database records.
 */
public class TokenInvalidException extends BaseException {

    /**
     * Constructs the exception mapping.
     *
     * @param message the validation invalid signature details
     */
    public TokenInvalidException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
