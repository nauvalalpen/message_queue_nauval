package com.messagequeue.exception;

/**
 * Base exception for all message queue related errors.
 * Provides a consistent way to handle errors throughout the application.
 */
public class MessageQueueException extends Exception {

    /**
     * Constructs a new MessageQueueException with the specified detail message.
     *
     * @param message the detail message
     */
    public MessageQueueException(String message) {
        super(message);
    }

    /**
     * Constructs a new MessageQueueException with the specified detail message and
     * cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public MessageQueueException(String message, Throwable cause) {
        super(message, cause);
    }
}
