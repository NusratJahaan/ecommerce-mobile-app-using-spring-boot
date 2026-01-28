package com.greenleaf.backend.service;

import com.greenleaf.backend.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    
    @Async
    public void sendWelcomeEmail(User user) {
        // Implement email sending logic
        // You can use JavaMailSender, SendGrid, AWS SES, etc.
        log.info("Sending welcome email to: {}", user.getEmail());
    }
    
    @Async
    public void sendPasswordResetEmail(String email, String resetToken) {
        log.info("Sending password reset email to: {}", email);
    }
}