package org.example.aitravelplanner_v01.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.example.aitravelplanner_v01.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

/**
 * Service implementation for constructing HTML email templates and sending emails.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine emailTemplateEngine;

    @Value("${app.mail.from:noreply@aitravelplanner.com}")
    private String fromEmail;

    /**
     * Constructs the email service injecting mail sender and custom template engine.
     *
     * @param mailSender          the JavaMailSender bean
     * @param emailTemplateEngine the custom isolated TemplateEngine for email views
     */
    public EmailServiceImpl(JavaMailSender mailSender,
                            @Qualifier("emailTemplateEngine") TemplateEngine emailTemplateEngine) {
        this.mailSender = mailSender;
        this.emailTemplateEngine = emailTemplateEngine;
    }

    @Override
    @Async("taskExecutor")
    public void sendVerificationEmail(String toEmail, String name, String verificationUrl) {
        try {
            Context context = new Context();
            context.setVariable("name", name);
            context.setVariable("verificationUrl", verificationUrl);

            String htmlContent = emailTemplateEngine.process("email_verification", context);
            sendHtmlEmail(toEmail, "Xác minh tài khoản - AI Travel Planner", htmlContent);
            log.info("Verification email sent successfully to {}", toEmail);
        } catch (Exception ex) {
            log.error("Failed to send verification email to {}", toEmail, ex);
        }
    }

    @Override
    @Async("taskExecutor")
    public void sendForgotPasswordEmail(String toEmail, String name, String resetUrl) {
        try {
            Context context = new Context();
            context.setVariable("name", name);
            context.setVariable("resetUrl", resetUrl);

            String htmlContent = emailTemplateEngine.process("forgot_password", context);
            sendHtmlEmail(toEmail, "Khôi phục mật khẩu - AI Travel Planner", htmlContent);
            log.info("Password reset email sent successfully to {}", toEmail);
        } catch (Exception ex) {
            log.error("Failed to send password reset email to {}", toEmail, ex);
        }
    }

    private void sendHtmlEmail(String toEmail, String subject, String htmlContent) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

        try {
            helper.setFrom(fromEmail, "AI Travel Planner");
        } catch (java.io.UnsupportedEncodingException e) {
            helper.setFrom(fromEmail);
        }
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(mimeMessage);
    }
}
