package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.*;
import org.example.aitravelplanner_v01.dto.response.AuthResponse;
import org.example.aitravelplanner_v01.dto.response.UserProfileResponse;
import org.example.aitravelplanner_v01.service.AuthService;
import org.example.aitravelplanner_v01.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller managing user login, registrations, and account security.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication Module", description = "Endpoints managing user credentials access, sessions, and recovery")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @Value("${app.jwt.cookie-secure:false}")
    private boolean cookieSecure;

    /**
     * Constructs the authentication controller via constructor injection.
     *
     * @param authService the credentials workflows handler service
     * @param userService the profile queries service
     */
    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    /**
     * Endpoint to register a new user in the system database.
     *
     * @param request the registration details request body
     * @param response the HTTP servlet response to write HttpOnly cookies to
     * @return an {@link ApiResponse} wrapping the generated AuthResponse
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new local account", description = "Validates inputs and registers a local account profile")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletResponse response) {
        AuthResponse authResponse = authService.register(request);
        setAuthCookies(response, authResponse);
        return ApiResponse.success(authResponse, "Registration completed successfully", "/api/v1/auth/register");
    }

    /**
     * Endpoint to authenticate user credentials.
     *
     * @param request the login credentials request body
     * @param response the HTTP servlet response to write HttpOnly cookies to
     * @return an {@link ApiResponse} wrapping the generated AuthResponse tokens
     */
    @PostMapping("/login")
    @Operation(summary = "Login user credentials", description = "Authenticates credentials and yields access tokens")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        AuthResponse authResponse = authService.login(request);
        setAuthCookies(response, authResponse);
        return ApiResponse.success(authResponse, "Login completed successfully", "/api/v1/auth/login");
    }

    /**
     * Endpoint to rotate/refresh access token.
     *
     * @param request the refresh token details request body
     * @param response the HTTP servlet response to write HttpOnly cookies to
     * @return an {@link ApiResponse} wrapping the rotated access token details
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT access token", description = "Swaps a valid refresh token for a rotated access token")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request, HttpServletResponse response) {
        AuthResponse authResponse = authService.refreshToken(request);
        setAuthCookies(response, authResponse);
        return ApiResponse.success(authResponse, "Access token refreshed successfully", "/api/v1/auth/refresh");
    }

    /**
     * Endpoint to trigger the password recovery flow.
     *
     * @param request the target account email request body
     * @return a successful empty {@link ApiResponse}
     */
    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset link", description = "Sends a temporary verification link to the email specified")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ApiResponse.success(null, "Password reset code dispatched successfully", "/api/v1/auth/forgot-password");
    }

    /**
     * Endpoint to modify recovery passwords.
     *
     * @param request the validation token and new password request body
     * @return a successful empty {@link ApiResponse}
     */
    @PostMapping("/reset-password")
    @Operation(summary = "Reset account password", description = "Sets new password credentials using a valid reset token")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.success(null, "Account password updated successfully", "/api/v1/auth/reset-password");
    }

    /**
     * Endpoint to invalidate active refresh tokens.
     *
     * @param request the logout session request body
     * @param refreshTokenFromCookie HttpOnly refresh token extracted from request cookies
     * @param response the HTTP servlet response to write expired cookies to
     * @return a successful empty {@link ApiResponse}
     */
    @PostMapping("/logout")
    @Operation(summary = "Log out user session", description = "Revokes refresh tokens database state to close session")
    public ApiResponse<Void> logout(
            @RequestBody(required = false) LogoutRequest request,
            @CookieValue(name = "refreshToken", required = false) String refreshTokenFromCookie,
            HttpServletResponse response) {
        
        String tokenToRevoke = null;
        if (request != null && StringUtils.hasText(request.refreshToken())) {
            tokenToRevoke = request.refreshToken();
        } else if (StringUtils.hasText(refreshTokenFromCookie)) {
            tokenToRevoke = refreshTokenFromCookie;
        }

        if (StringUtils.hasText(tokenToRevoke)) {
            authService.logout(new LogoutRequest(tokenToRevoke));
        }

        clearAuthCookies(response);
        return ApiResponse.success(null, "Logout completed successfully", "/api/v1/auth/logout");
    }

    /**
     * Endpoint to resolve current authenticated user principal details.
     *
     * @return an {@link ApiResponse} wrapping the user profile details
     */
    @GetMapping("/me")
    @Operation(summary = "Get current authenticated profile details", description = "Returns active user information context")
    public ApiResponse<UserProfileResponse> getCurrentUser() {
        UserProfileResponse response = userService.getCurrentUser();
        return ApiResponse.success(response, "User profile retrieved successfully", "/api/v1/auth/me");
    }

    private void setAuthCookies(HttpServletResponse httpResponse, AuthResponse authResponse) {
        // Access token cookie
        ResponseCookie tokenCookie = ResponseCookie.from("token", authResponse.accessToken())
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(authResponse.expiresIn() / 1000)
                .sameSite("Strict")
                .build();

        // Refresh token cookie
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", authResponse.refreshToken())
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(604800) // 7 days in seconds
                .sameSite("Strict")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, tokenCookie.toString());
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    private void clearAuthCookies(HttpServletResponse httpResponse) {
        ResponseCookie tokenCookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, tokenCookie.toString());
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }
}
