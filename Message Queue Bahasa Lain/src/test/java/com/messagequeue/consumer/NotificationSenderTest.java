package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

@DisplayName("EmailNotificationSender Test Suite")
class EmailNotificationSenderTest {

    private final EmailNotificationSender sender = new EmailNotificationSender();

    @Test
    @DisplayName("should send email notification without throwing exception")
    void testSendNotification() {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());

        // Should not throw any exception
        assertThatCode(() -> sender.sendNotification(message))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should reject null message")
    void testSendNotificationNull() {
        assertThatThrownBy(() -> sender.sendNotification(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should return correct sender type")
    void testGetSenderType() {
        assertThat(sender.getSenderType()).isEqualTo("EMAIL");
    }
}

@DisplayName("SmsNotificationSender Test Suite")
class SmsNotificationSenderTest {

    private final SmsNotificationSender sender = new SmsNotificationSender();

    @Test
    @DisplayName("should send SMS notification without throwing exception")
    void testSendNotification() {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());

        assertThatCode(() -> sender.sendNotification(message))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should return correct sender type")
    void testGetSenderType() {
        assertThat(sender.getSenderType()).isEqualTo("SMS");
    }
}

@DisplayName("FcmNotificationSender Test Suite")
class FcmNotificationSenderTest {

    private final FcmNotificationSender sender = new FcmNotificationSender();

    @Test
    @DisplayName("should send FCM notification without throwing exception")
    void testSendNotification() {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());

        assertThatCode(() -> sender.sendNotification(message))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should return correct sender type")
    void testGetSenderType() {
        assertThat(sender.getSenderType()).isEqualTo("FCM");
    }
}
