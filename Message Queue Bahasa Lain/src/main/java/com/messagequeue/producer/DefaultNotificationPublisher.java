package com.messagequeue.producer;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessagePublicationException;
import com.messagequeue.exception.MessageQueueException;
import com.messagequeue.queue.MessageQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Default implementation of NotificationPublisher.
 * Delegates publishing operations to the underlying MessageQueue.
 * 
 * Single Responsibility: Publishes messages to the queue.
 * Depends on abstraction: Uses MessageQueue interface.
 */
public class DefaultNotificationPublisher implements NotificationPublisher {

    private static final Logger logger = LoggerFactory.getLogger(DefaultNotificationPublisher.class);
    private final MessageQueue messageQueue;

    /**
     * Constructs a new DefaultNotificationPublisher.
     *
     * @param messageQueue the underlying message queue (must not be null)
     * @throws IllegalArgumentException if messageQueue is null
     */
    public DefaultNotificationPublisher(MessageQueue messageQueue) {
        this.messageQueue = Objects.requireNonNull(messageQueue, "messageQueue must not be null");
    }

    @Override
    public void publish(NotificationMessage message) throws MessagePublicationException {
        Objects.requireNonNull(message, "message must not be null");
        try {
            logger.debug("Publishing notification: {}", message);
            messageQueue.publishMessage(message);
            logger.info("Notification published successfully for orderId: {}", message.getOrderId());
        } catch (MessageQueueException e) {
            if (e instanceof MessagePublicationException) {
                throw (MessagePublicationException) e;
            }
            throw new MessagePublicationException("Failed to publish message: " + e.getMessage(), e);
        }
    }
}
