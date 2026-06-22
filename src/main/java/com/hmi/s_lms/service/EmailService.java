package com.hmi.s_lms.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendRegistrationLink(String toEmail, String orgName, String orgSlug, Long orgId) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("🎉 " + orgName + " LMS - Admin Registration Link");

            String registerUrl = "http://localhost:5173/" + orgSlug + "/register?orgId=" + orgId;

            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 20px; max-width: 500px; border: 1px solid #e2e8f0; border-radius: 12px;'>"
                    + "<h2 style='color: #0f172a;'>Welcome to " + orgName + "!</h2>"
                    + "<p style='color: #475569;'>Your organization workspace has been created successfully. Please click the button below to register your Admin Account:</p>"
                    + "<a href='" + registerUrl + "' style='background-color: #0284c7; color: white; padding: 12px 24px; text-decoration: none; border-radius: 8px; display: inline-block; font-weight: bold; margin-top: 10px; margin-bottom: 20px;'>Create Admin Account</a>"
                    + "<hr style='border: 0; border-top: 1px solid #e2e8f0;' />"
                    + "<p style='font-size: 12px; color: #94a3b8;'>If the button doesn't work, copy and paste this link into your browser:<br/>" + registerUrl + "</p>"
                    + "</div>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send registration email", e);
        }
    }

    public void sendLoginLink(String toEmail, String orgName, String orgSlug) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("🚀 " + orgName + " LMS - Workspace Login Link");

            String loginUrl = "http://localhost:5173/" + orgSlug + "/login";

            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 20px; max-width: 500px; border: 1px solid #e2e8f0; border-radius: 12px;'>"
                    + "<h2 style='color: #065f46;'>🎉 Registration Successful!</h2>"
                    + "<p style='color: #475569;'>Your account is ready. You can now securely log in to your private workspace dashboard:</p>"
                    + "<a href='" + loginUrl + "' style='background-color: #0284c7; color: white; padding: 12px 24px; text-decoration: none; border-radius: 8px; display: inline-block; font-weight: bold; margin-top: 10px; margin-bottom: 20px;'>Login to Workspace</a>"
                    + "<hr style='border: 0; border-top: 1px solid #e2e8f0;' />"
                    + "<p style='font-size: 12px; color: #94a3b8;'>Workspace URL: <br/>" + loginUrl + "</p>"
                    + "</div>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send login email", e);
        }
    }
}