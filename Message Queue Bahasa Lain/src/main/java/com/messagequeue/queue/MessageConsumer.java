package com.messagequeue.queue;

import com.messagequeue.core.NotificationMessage;

/**
 * Callback interface for handling consumed messages.
 * Implementations define how to process a received message.
 */
public interface MessageConsumer {

    /**
     * Called when a message is received from the queue.
     * Implementations should process the message and should not throw exceptions.
     * Exceptions will be logged and the message may not be acknowledged.
     *
     * @param message the received notification message
     */
    void onMessageReceived(NotificationMessage message);

    /**
     * Called when an error occurs during message consumption.
     * Allows the consumer to handle errors gracefully.
     *
     * @param exception the exception that occurred
     */
    void onError(Exception exception);
}
