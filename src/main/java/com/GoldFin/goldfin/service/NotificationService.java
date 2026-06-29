package com.GoldFin.goldfin.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends email/SMS notifications. Email is sent only if mail credentials are configured;
 * otherwise messages are logged (safe for local development).
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            return;
        }
        if (mailSender == null) {
            log.info("[EMAIL - simulated] to={} subject={} body={}", to, subject, body);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.warn("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    public void sendSms(String mobile, String message) {
        // Plug in an SMS gateway (Twilio, MSG91, ...) here. Logged for local dev.
        log.info("[SMS - simulated] to={} message={}", mobile, message);
    }
}
