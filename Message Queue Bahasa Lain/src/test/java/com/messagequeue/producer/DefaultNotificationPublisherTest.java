package com.messagequeue.producer;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessagePublicationException;
import com.messagequeue.exception.MessageQueueException;
import com.messagequeue.queue.MessageQueue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DefaultNotificationPublisher Test Suite")
class DefaultNotificationPublisherTest {

    @Mock
    private MessageQueue mockMessageQueue;

    private DefaultNotificationPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new DefaultNotificationPublisher(mockMessageQueue);
    }

    @Test
    @DisplayName("should publish message to queue")
    void testPublishMessage() throws MessagePublicationException, MessageQueueException {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());

        publisher.publish(message);

        verify(mockMessageQueue, times(1)).publishMessage(message);
    }

    @Test
    @DisplayName("should reject null message")
    void testPublishNullMessage() {
        assertThatThrownBy(() -> publisher.publish(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should propagate queue exceptions")
    void testPublishMessageThrowsException() throws MessagePublicationException, MessageQueueException {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());
        doThrow(new MessagePublicationException("Connection failed"))
                .when(mockMessageQueue).publishMessage(any());

        assertThatThrownBy(() -> publisher.publish(message))
                .isInstanceOf(MessagePublicationException.class)
                .hasMessageContaining("Connection failed");
    }

    @Test
    @DisplayName("should reject null queue in constructor")
    void testConstructorWithNullQueue() {
        assertThatThrownBy(() -> new DefaultNotificationPublisher(null))
                .isInstanceOf(NullPointerException.class);
    }
}
