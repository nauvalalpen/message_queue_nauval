package com.messagequeue.exception;

/**
 * Exception thrown when message publishing operations fail.
 */
public class MessagePublicationException extends MessageQueueException {

    /**
     * Constructs a new MessagePublicationException with the specified detail
     * message.
     *
     * @param message the detail message
     */
    public MessagePublicationException(String message) {
        super(message);
    }

    /**
     * Constructs a new MessagePublicationException with the specified detail
     * message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public MessagePublicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
