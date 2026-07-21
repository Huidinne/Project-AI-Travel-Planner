package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.*;
import org.example.aitravelplanner_v01.dto.response.AuthResponse;

/**
 * Service interface defining user identity and session management contracts.
 */
public interface AuthService {

    /**
     * Registers a new user account in the system database.
     *
     * @param request the registration details request
     * @return the successful authentication tokens payload
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates local user credentials and issues tokens.
     *
     * @param request the login credentials request
     * @return the authentication tokens payload
     */
    AuthResponse login(LoginRequest request);

    /**
     * Invalidates the active refresh token and terminates the user session.
     *
     * @param request the logout session request details
     */
    void logout(LogoutRequest request);

    /**
     * Validates a refresh token and generates a new access token.
     *
     * @param request the refresh token verification request
     * @return the rotated authentication tokens payload
     */
    AuthResponse refreshToken(RefreshTokenRequest request);

    /**
     * Initiates the password recovery flow, creating temporary validation tokens.
     *
     * @param request the target account email request
     */
    void forgotPassword(ForgotPasswordRequest request);

    /**
     * Verifies the recovery token and configures a new hashed password.
     *
     * @param request the verification token and new password parameters
     */
    void resetPassword(ResetPasswordRequest request);
}
