package com.messagequeue.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.assertj.core.api.Assertions.*;

import java.time.Instant;

@DisplayName("NotificationMessage Test Suite")
class NotificationMessageTest {

    @Test
    @DisplayName("should create valid notification message")
    void testConstructValidMessage() {
        String orderId = "ORDER-123";
        String userId = "USER-456";
        String content = "Order confirmed";
        Instant timestamp = Instant.now();

        NotificationMessage message = new NotificationMessage(orderId, userId, content, timestamp);

        assertThat(message.getOrderId()).isEqualTo(orderId);
        assertThat(message.getUserId()).isEqualTo(userId);
        assertThat(message.getContent()).isEqualTo(content);
        assertThat(message.getTimestamp()).isEqualTo(timestamp);
    }

    @Test
    @DisplayName("should reject null order ID")
    void testNullOrderId() {
        assertThatThrownBy(() -> new NotificationMessage(null, "USER-456", "content", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("orderId");
    }

    @Test
    @DisplayName("should reject empty order ID")
    void testEmptyOrderId() {
        assertThatThrownBy(() -> new NotificationMessage("", "USER-456", "content", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("orderId");
    }

    @Test
    @DisplayName("should reject null user ID")
    void testNullUserId() {
        assertThatThrownBy(() -> new NotificationMessage("ORDER-123", null, "content", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("userId");
    }

    @Test
    @DisplayName("should reject empty content")
    void testEmptyContent() {
        assertThatThrownBy(() -> new NotificationMessage("ORDER-123", "USER-456", "  ", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("content");
    }

    @Test
    @DisplayName("should reject null timestamp")
    void testNullTimestamp() {
        assertThatThrownBy(() -> new NotificationMessage("ORDER-123", "USER-456", "content", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should test equality between identical messages")
    void testEquality() {
        Instant now = Instant.now();
        NotificationMessage msg1 = new NotificationMessage("ORDER-123", "USER-456", "content", now);
        NotificationMessage msg2 = new NotificationMessage("ORDER-123", "USER-456", "content", now);

        assertThat(msg1).isEqualTo(msg2);
    }

    @Test
    @DisplayName("should test inequality between different messages")
    void testInequality() {
        Instant now = Instant.now();
        NotificationMessage msg1 = new NotificationMessage("ORDER-123", "USER-456", "content1", now);
        NotificationMessage msg2 = new NotificationMessage("ORDER-123", "USER-456", "content2", now);

        assertThat(msg1).isNotEqualTo(msg2);
    }

    @Test
    @DisplayName("should trim whitespace from fields")
    void testWhitespaceTrimming() {
        NotificationMessage message = new NotificationMessage("  ORDER-123  ", "  USER-456  ", "  content  ",
                Instant.now());

        assertThat(message.getOrderId()).isEqualTo("ORDER-123");
        assertThat(message.getUserId()).isEqualTo("USER-456");
        assertThat(message.getContent()).isEqualTo("content");
    }
}
