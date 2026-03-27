package com.messagequeue.queue;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessageQueueException;
import java.io.Closeable;
import java.io.IOException;

/**
 * Interface for message queue operations.
 * Defines the contract for publishing and consuming messages.
 * Implementations should handle all queue-specific details (RabbitMQ, etc).
 */
public interface MessageQueue extends Closeable {

    /**
     * Publishes a message to the default exchange.
     *
     * @param message the message to publish
     * @throws MessageQueueException    if publication fails
     * @throws IllegalArgumentException if message is null
     */
    void publishMessage(NotificationMessage message) throws MessageQueueException;

    /**
     * Starts consuming messages from a named queue for a specific service.
     * The implementation should launch a background thread/goroutine to listen for
     * messages.
     *
     * @param serviceName the name of the consuming service (e.g., "EMAIL", "SMS",
     *                    "FCM")
     * @param consumer    the callback to invoke when a message is received
     * @throws MessageQueueException    if consumption setup fails
     * @throws IllegalArgumentException if serviceName or consumer is null
     */
    void startConsuming(String serviceName, MessageConsumer consumer) throws MessageQueueException;

    /**
     * Closes all queue connections and resources.
     *
     * @throws IOException if closing fails
     */
    @Override
    void close() throws IOException;

    /**
     * Checks if the queue connection is still active.
     *
     * @return true if connected, false otherwise
     */
    boolean isConnected();
}
