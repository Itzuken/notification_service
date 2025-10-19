package com.example.notification_service.service;

import com.example.notification_service.dto.UserEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final EmailService emailService;

    @Autowired
    public KafkaConsumerService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "${app.kafka.topic:user-events}", groupId = "notification-group")
    public void consumeUserEvent(UserEventDTO userEvent) {
        logger.info("Received user event: {}", userEvent);

        try {
            String subject = "";
            String message = "";

            if ("CREATE".equals(userEvent.getOperation())) {
                subject = "Добро пожаловать!";
                message = String.format("Здравствуйте, %s! Ваш аккаунт на сайте был успешно создан.",
                        userEvent.getUserName() != null ? userEvent.getUserName() : "");
            } else if ("DELETE".equals(userEvent.getOperation())) {
                subject = "Аккаунт удален";
                message = "Здравствуйте! Ваш аккаунт был удалён.";
            }

            emailService.sendEmail(userEvent.getEmail(), subject, message);
            logger.info("Email sent successfully to: {}", userEvent.getEmail());

        } catch (Exception e) {
            logger.error("Failed to send email for event: {}", userEvent, e);
        }
    }
}