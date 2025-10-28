package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${mail.from.email:noreply@yourdomain.com}")
    private String fromEmail;

    @Value("${mail.from.name:Demo Application}")
    private String fromName;

    /**
     * Send verification email using Gmail SMTP
     */
    public void sendVerificationEmail(String toEmail, String username, String verifyCode) {
        try {
            String subject = "Please Verify Your Account";
            String text = String.format(
                    "Hello %s,\n\n" +
                            "Thank you for registering!\n\n" +
                            "Please use the following verification code to activate your account:\n\n" +
                            "Verification Code: %s\n\n" +
                            "Or use this link to verify: http://localhost:8080/api/auth/verify?username=%s&code=%s\n\n"
                            +
                            "If you did not create this account, please ignore this email.\n\n" +
                            "Best regards,\n" +
                            "The Team",
                    username, verifyCode, username, verifyCode);

            sendEmail(toEmail, subject, text);
        } catch (Exception e) {
            System.err.println("Failed to send verification email: " + e.getMessage());
            throw new RuntimeException("Failed to send verification email", e);
        }
    }

    /**
     * Send new user credentials email (for admin-created users)
     */
    public void sendNewUserEmail(String toEmail, String username, String password) {
        try {
            String subject = "Welcome to the System - Your Account Details";
            String text = String.format(
                    "Hello %s,\n\n" +
                            "Your account has been created by an administrator.\n\n" +
                            "Your login credentials:\n" +
                            "Username: %s\n" +
                            "Password: %s\n\n" +
                            "Your account is already activated and ready to use.\n" +
                            "Please change your password after your first login.\n\n" +
                            "Best regards,\n" +
                            "Admin Team",
                    username, username, password);

            sendEmail(toEmail, subject, text);
        } catch (Exception e) {
            System.err.println("Failed to send new user email: " + e.getMessage());
            // Don't throw exception for admin-created users
        }
    }

    /**
     * Generic method to send email via Gmail SMTP
     */
    private void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(String.format("%s <%s>", fromName, fromEmail));
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            System.out.println("Email sent successfully to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
