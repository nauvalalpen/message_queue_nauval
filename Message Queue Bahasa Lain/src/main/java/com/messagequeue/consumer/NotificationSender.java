package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;

/**
 * Interface for sending notifications through a specific channel.
 * Implementations handle the actual sending via email, SMS, FCM, etc.
 */
public interface NotificationSender {

    /**
     * Sends a notification through the specific channel.
     * Implementations should handle errors gracefully and log appropriately.
     *
     * @param message the message to send (must not be null)
     */
    void sendNotification(NotificationMessage message);

    /**
     * Returns the name/type of this notification sender.
     *
     * @return the sender type (e.g., "EMAIL", "SMS", "FCM")
     */
    String getSenderType();
}
