package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Sends notifications via SMS.
 * Currently a placeholder implementation that logs the notification.
 * 
 * In production, this would integrate with an SMS service (Twilio, AWS SNS,
 * etc).
 */
public class SmsNotificationSender implements NotificationSender {

    private static final Logger logger = LoggerFactory.getLogger(SmsNotificationSender.class);
    private static final String SENDER_TYPE = "SMS";

    @Override
    public void sendNotification(NotificationMessage message) {
        Objects.requireNonNull(message, "message must not be null");
        logger.info("[{}] Sending SMS notification to user: {} for order: {}",
                SENDER_TYPE, message.getUserId(), message.getOrderId());
        logger.debug("[{}] Content: {}", SENDER_TYPE, message.getContent());

        // TODO: Integrate with actual SMS service
        // Example: smsService.sendSms(message.getUserId(), message.getContent());
    }

    @Override
    public String getSenderType() {
        return SENDER_TYPE;
    }
}
