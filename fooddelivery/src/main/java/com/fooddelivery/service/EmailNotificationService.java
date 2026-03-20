package com.fooddelivery.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Async
    public void sendWelcomeEmail(String to, String firstName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);
            helper.setTo(to);
            helper.setSubject("Welcome to Food Delivery");
            helper.setText("Hi " + firstName + ", your account was created successfully.");
            mailSender.send(message);
        } catch (Exception ex) {
            log.error("Failed to send welcome email to {}", to, ex);
        }
    }

    @Async
    public void sendOrderStatusEmail(String to, String firstName, String status) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);
            helper.setTo(to);
            helper.setSubject("Order Status Update");
            helper.setText("Hi " + firstName + ", your order status is now " + status + ".");
            mailSender.send(message);
        } catch (Exception ex) {
            log.error("Failed to send order status email to {}", to, ex);
        }
    }

    @Async
    public void sendPaymentSuccessEmail(String to, String firstName, String orderRef) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);
            helper.setTo(to);
            helper.setSubject("Payment Confirmed");
            helper.setText("Hi " + firstName + ", payment confirmed for order " + orderRef + ".");
            mailSender.send(message);
        } catch (Exception ex) {
            log.error("Failed to send payment email to {}", to, ex);
        }
    }
}
