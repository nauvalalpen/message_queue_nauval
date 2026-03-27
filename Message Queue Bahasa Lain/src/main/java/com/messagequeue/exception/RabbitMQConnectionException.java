package com.messagequeue.exception;

/**
 * Exception thrown when RabbitMQ connection operations fail.
 */
public class RabbitMQConnectionException extends MessageQueueException {

    /**
     * Constructs a new RabbitMQConnectionException with the specified detail
     * message.
     *
     * @param message the detail message
     */
    public RabbitMQConnectionException(String message) {
        super(message);
    }

    /**
     * Constructs a new RabbitMQConnectionException with the specified detail
     * message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public RabbitMQConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
