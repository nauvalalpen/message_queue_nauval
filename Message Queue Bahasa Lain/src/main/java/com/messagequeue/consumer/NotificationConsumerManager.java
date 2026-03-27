package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessageConsumptionException;
import com.messagequeue.exception.MessageQueueException;
import com.messagequeue.queue.MessageConsumer;
import com.messagequeue.queue.MessageQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Manages message consumption for a specific notification service.
 * Connects to the message queue and delegates received messages to a
 * NotificationSender.
 * 
 * Single Responsibility: Manage consumption for one notification channel.
 */
public class NotificationConsumerManager implements MessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumerManager.class);

    private final String serviceName;
    private final NotificationSender notificationSender;

    /**
     * Constructs a new NotificationConsumerManager.
     *
     * @param serviceName        the name of the service (e.g., "EMAIL", "SMS",
     *                           "FCM")
     * @param notificationSender the sender to use for processing messages
     */
    public NotificationConsumerManager(String serviceName, NotificationSender notificationSender) {
        this.serviceName = validateServiceName(serviceName);
        this.notificationSender = Objects.requireNonNull(notificationSender, "notificationSender must not be null");
    }

    /**
     * Starts consuming messages from the queue.
     *
     * @param messageQueue the message queue to consume from
     * @throws MessageConsumptionException if consumption startup fails
     */
    public void startConsuming(MessageQueue messageQueue) throws MessageConsumptionException {
        Objects.requireNonNull(messageQueue, "messageQueue must not be null");
        try {
            logger.info("Starting message consumption for service: {}", serviceName);
            messageQueue.startConsuming(serviceName, this);
        } catch (MessageQueueException e) {
            throw new MessageConsumptionException("Failed to start consuming messages for " + serviceName, e);
        }
    }

    @Override
    public void onMessageReceived(NotificationMessage message) {
        try {
            logger.debug("[{}] Received message: {}", serviceName, message);
            notificationSender.sendNotification(message);
            logger.info("[{}] Message processed successfully for orderId: {}", serviceName, message.getOrderId());
        } catch (Exception e) {
            logger.error("[{}] Error processing message", serviceName, e);
        }
    }

    @Override
    public void onError(Exception exception) {
        logger.error("[{}] Consumer error occurred", serviceName, exception);
    }

    /**
     * Validates the service name.
     *
     * @param name the name to validate
     * @return the validated name
     * @throws IllegalArgumentException if invalid
     */
    private static String validateServiceName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("serviceName must not be null or empty");
        }
        return name.trim();
    }

    /**
     * Returns the service name this manager handles.
     *
     * @return the service name
     */
    public String getServiceName() {
        return serviceName;
    }
}
