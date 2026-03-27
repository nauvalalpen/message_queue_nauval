package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Sends notifications via email.
 * Currently a placeholder implementation that logs the notification.
 * 
 * In production, this would integrate with an email service (SMTP, SendGrid,
 * etc).
 */
public class EmailNotificationSender implements NotificationSender {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationSender.class);
    private static final String SENDER_TYPE = "EMAIL";

    @Override
    public void sendNotification(NotificationMessage message) {
        Objects.requireNonNull(message, "message must not be null");
        logger.info("[{}] Sending notification to user: {} for order: {}",
                SENDER_TYPE, message.getUserId(), message.getOrderId());
        logger.debug("[{}] Content: {}", SENDER_TYPE, message.getContent());

        // TODO: Integrate with actual email service
        // Example: emailService.sendEmail(message.getUserId(), message.getContent());
    }

    @Override
    public String getSenderType() {
        return SENDER_TYPE;
    }
}
