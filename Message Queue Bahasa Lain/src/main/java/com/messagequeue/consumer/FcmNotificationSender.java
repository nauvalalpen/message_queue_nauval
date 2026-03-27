package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Sends notifications via Firebase Cloud Messaging (FCM).
 * Currently a placeholder implementation that logs the notification.
 * 
 * In production, this would integrate with Firebase Cloud Messaging service.
 */
public class FcmNotificationSender implements NotificationSender {

    private static final Logger logger = LoggerFactory.getLogger(FcmNotificationSender.class);
    private static final String SENDER_TYPE = "FCM";

    @Override
    public void sendNotification(NotificationMessage message) {
        Objects.requireNonNull(message, "message must not be null");
        logger.info("[{}] Sending push notification to user: {} for order: {}",
                SENDER_TYPE, message.getUserId(), message.getOrderId());
        logger.debug("[{}] Content: {}", SENDER_TYPE, message.getContent());

        // TODO: Integrate with actual FCM service
        // Example: fcmService.sendPushNotification(message.getUserId(),
        // message.getContent());
    }

    @Override
    public String getSenderType() {
        return SENDER_TYPE;
    }
}
