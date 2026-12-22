
package com.moorthys.kitchen.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.recovery.emails}")
    private String[] recoveryEmails;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOwnerPasswordResetEmail(String resetLink) {

        for (String email : recoveryEmails) {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(email);
            message.setSubject(
                    "Moorthys Cloud Kitchen - Owner Password Reset"
            );

            message.setText(
                    "A password reset was requested for the Owner account.\n\n"
                            + "Use this secure link to reset the password:\n\n"
                            + resetLink
                            + "\n\nThis link expires in 15 minutes and can only be used once.\n"
                            + "If you did not request this, ignore this email."
            );

            mailSender.send(message);
        }
    }

    public void sendAdminPasswordResetEmail(String recipientEmail, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("Moorthys Cloud Kitchen - Admin Password Reset");
        message.setText(
                "A password reset was requested for your Moorthys admin account.\n\n"
                        + "Use this secure link to reset the password:\n\n"
                        + resetLink
                        + "\n\nThis link expires in 15 minutes and can only be used once.\n"
                        + "If you did not request this, ignore this email."
        );
        mailSender.send(message);
    }

    public void sendCustomerPasswordResetEmail(String recipientEmail, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("Moorthys Cloud Kitchen - Password Reset");
        message.setText(
                "A password reset was requested for your Moorthys account.\n\n"
                        + "Use this secure link to reset your password:\n\n"
                        + resetLink
                        + "\n\nThis link expires in 15 minutes and can only be used once.\n"
                        + "If you did not request this, ignore this email."
        );
        mailSender.send(message);
    }
}
