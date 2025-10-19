package com.example.notification_service.controller;

import com.example.notification_service.dto.EmailRequestDTO;
import com.example.notification_service.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    @Autowired
    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/email")
    public ResponseEntity<String> sendEmail(@Valid @RequestBody EmailRequestDTO emailRequest) {
        try {
            emailService.sendEmail(
                    emailRequest.getEmail(),
                    emailRequest.getSubject(),
                    emailRequest.getMessage()
            );
            return ResponseEntity.ok("Email sent successfully to: " + emailRequest.getEmail());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send email: " + e.getMessage());
        }
    }
}