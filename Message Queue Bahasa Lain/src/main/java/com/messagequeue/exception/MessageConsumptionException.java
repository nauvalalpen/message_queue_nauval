package com.messagequeue.exception;

/**
 * Exception thrown when message consumption operations fail.
 */
public class MessageConsumptionException extends MessageQueueException {

    /**
     * Constructs a new MessageConsumptionException with the specified detail
     * message.
     *
     * @param message the detail message
     */
    public MessageConsumptionException(String message) {
        super(message);
    }

    /**
     * Constructs a new MessageConsumptionException with the specified detail
     * message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public MessageConsumptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
