package com.messagequeue.producer;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessagePublicationException;

/**
 * Interface for publishing notification messages.
 * Abstracts the details of message publishing from clients.
 */
public interface NotificationPublisher {

    /**
     * Publishes a notification message.
     *
     * @param message the message to publish (must not be null)
     * @throws MessagePublicationException if publication fails
     * @throws IllegalArgumentException    if message is null
     */
    void publish(NotificationMessage message) throws MessagePublicationException;
}
