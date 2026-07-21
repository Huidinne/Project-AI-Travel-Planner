package org.example.aitravelplanner_v01.service;

/**
 * Service interface specifying contract methods to dispatch transactional emails.
 */
public interface EmailService {

    /**
     * Dispatches verification registration email containing the validation link.
     *
     * @param toEmail         the user destination email
     * @param name            the recipient name
     * @param verificationUrl the validation redirection link
     */
    void sendVerificationEmail(String toEmail, String name, String verificationUrl);

    /**
     * Dispatches password recovery notification email containing recovery link.
     *
     * @param toEmail  the user destination email
     * @param name     the recipient name
     * @param resetUrl the password recovery verification link
     */
    void sendForgotPasswordEmail(String toEmail, String name, String resetUrl);
}
