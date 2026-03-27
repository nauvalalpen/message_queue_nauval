package com.messagequeue.exception;

/**
 * Exception thrown when message validation fails.
 */
public class InvalidMessageException extends MessageQueueException {

    /**
     * Constructs a new InvalidMessageException with the specified detail message.
     *
     * @param message the detail message
     */
    public InvalidMessageException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidMessageException with the specified detail message
     * and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public InvalidMessageException(String message, Throwable cause) {
        super(message, cause);
    }
}
