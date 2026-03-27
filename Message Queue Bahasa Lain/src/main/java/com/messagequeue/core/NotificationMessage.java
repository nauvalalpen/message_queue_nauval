package com.messagequeue.core;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a notification message to be published through the queue.
 * This class is immutable and thread-safe.
 *
 * Fields:
 * - orderId: Unique identifier for the order
 * - userId: Unique identifier for the user
 * - content: The notification message content
 * - timestamp: When the message was created
 */
public final class NotificationMessage {

    private final String orderId;
    private final String userId;
    private final String content;
    private final Instant timestamp;

    /**
     * Constructs a new NotificationMessage with the specified details.
     *
     * @param orderId   the order ID (must not be null or empty)
     * @param userId    the user ID (must not be null or empty)
     * @param content   the message content (must not be null or empty)
     * @param timestamp the message timestamp (must not be null)
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public NotificationMessage(String orderId, String userId, String content, Instant timestamp) {
        this.orderId = validateNotEmpty(orderId, "orderId");
        this.userId = validateNotEmpty(userId, "userId");
        this.content = validateNotEmpty(content, "content");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp must not be null");
    }

    /**
     * Validates that the provided string is not null or empty.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field for error messages
     * @return the validated value
     * @throws IllegalArgumentException if the value is null or empty
     */
    private static String validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or empty");
        }
        return value.trim();
    }

    /**
     * Returns the order ID of this message.
     *
     * @return the order ID
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Returns the user ID of this message.
     *
     * @return the user ID
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Returns the content of this message.
     *
     * @return the message content
     */
    public String getContent() {
        return content;
    }

    /**
     * Returns the timestamp when this message was created.
     *
     * @return the message timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (other == null || getClass() != other.getClass())
            return false;
        NotificationMessage that = (NotificationMessage) other;
        return Objects.equals(orderId, that.orderId)
                && Objects.equals(userId, that.userId)
                && Objects.equals(content, that.content)
                && Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, userId, content, timestamp);
    }

    @Override
    public String toString() {
        return "NotificationMessage{"
                + "orderId='" + orderId + '\''
                + ", userId='" + userId + '\''
                + ", content='" + content + '\''
                + ", timestamp=" + timestamp
                + '}';
    }
}
