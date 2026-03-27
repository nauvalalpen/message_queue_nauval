package com.messagequeue.consumer;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessageConsumptionException;
import com.messagequeue.exception.MessageQueueException;
import com.messagequeue.queue.MessageQueue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationConsumerManager Test Suite")
class NotificationConsumerManagerTest {

    @Mock
    private NotificationSender mockSender;

    @Mock
    private MessageQueue mockQueue;

    private NotificationConsumerManager consumerManager;

    @BeforeEach
    void setUp() {
        consumerManager = new NotificationConsumerManager("TEST-SERVICE", mockSender);
    }

    @Test
    @DisplayName("should start consuming from queue")
    void testStartConsuming() throws MessageConsumptionException, MessageQueueException {
        consumerManager.startConsuming(mockQueue);

        verify(mockQueue, times(1)).startConsuming(eq("TEST-SERVICE"), any());
    }

    @Test
    @DisplayName("should handle received message")
    void testOnMessageReceived() {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());

        consumerManager.onMessageReceived(message);

        verify(mockSender, times(1)).sendNotification(message);
    }

    @Test
    @DisplayName("should handle consumption errors gracefully")
    void testOnError() {
        Exception exception = new RuntimeException("Test error");

        consumerManager.onError(exception);

        // Verify no exception is thrown and sender is not called
        verify(mockSender, never()).sendNotification(any());
    }

    @Test
    @DisplayName("should reject null service name")
    void testConstructorWithNullServiceName() {
        assertThatThrownBy(() -> new NotificationConsumerManager(null, mockSender))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("should reject null sender")
    void testConstructorWithNullSender() {
        assertThatThrownBy(() -> new NotificationConsumerManager("SERVICE", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should reject null queue in startConsuming")
    void testStartConsumingWithNullQueue() {
        assertThatThrownBy(() -> consumerManager.startConsuming(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should return service name")
    void testGetServiceName() {
        assertThat(consumerManager.getServiceName()).isEqualTo("TEST-SERVICE");
    }
}
