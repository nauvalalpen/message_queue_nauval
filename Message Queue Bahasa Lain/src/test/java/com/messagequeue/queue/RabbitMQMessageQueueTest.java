package com.messagequeue.queue;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessageConsumptionException;
import com.messagequeue.exception.MessagePublicationException;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RabbitMQMessageQueue Test Suite")
class RabbitMQMessageQueueTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private Channel mockChannel;

    private RabbitMQMessageQueue messageQueue;

    @BeforeEach
    void setUp() throws IOException {
        lenient().when(mockConnection.createChannel()).thenReturn(mockChannel);
        lenient().when(mockConnection.isOpen()).thenReturn(true);
        messageQueue = new RabbitMQMessageQueue(mockConnection, "test-exchange");
    }

    @Test
    @DisplayName("should construct with valid parameters")
    void testConstructorWithValidParameters() {
        assertThat(messageQueue).isNotNull();
        assertThat(messageQueue.isConnected()).isTrue();
    }

    @Test
    @DisplayName("should reject null connection")
    void testConstructorWithNullConnection() {
        assertThatThrownBy(() -> new RabbitMQMessageQueue(null, "exchange"))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should reject null exchange name")
    void testConstructorWithNullExchange() {
        assertThatThrownBy(() -> new RabbitMQMessageQueue(mockConnection, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("should publish message successfully")
    void testPublishMessage() throws IOException, MessagePublicationException {
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Test", Instant.now());

        messageQueue.publishMessage(message);

        verify(mockChannel).exchangeDeclare(eq("test-exchange"), anyString(), anyBoolean(), anyBoolean(), anyBoolean(),
                any());
        verify(mockChannel).basicPublish(eq("test-exchange"), eq(""), any(), any(byte[].class));
    }

    @Test
    @DisplayName("should reject null message on publish")
    void testPublishNullMessage() {
        assertThatThrownBy(() -> messageQueue.publishMessage(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should start consuming successfully")
    void testStartConsuming() throws IOException, MessageConsumptionException {
        MessageConsumer mockConsumer = mock(MessageConsumer.class);

        messageQueue.startConsuming("TEST-SERVICE", mockConsumer);

        verify(mockChannel).queueDeclare("TEST-SERVICE", true, false, false, null);
        verify(mockChannel).queueBind("TEST-SERVICE", "test-exchange", "");
    }

    @Test
    @DisplayName("should reject null service name on consume")
    void testStartConsumingWithNullService() {
        MessageConsumer mockConsumer = mock(MessageConsumer.class);

        assertThatThrownBy(() -> messageQueue.startConsuming(null, mockConsumer))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("should reject null consumer")
    void testStartConsumingWithNullConsumer() {
        assertThatThrownBy(() -> messageQueue.startConsuming("SERVICE", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should close connection and channels")
    void testClose() throws IOException, TimeoutException {
        messageQueue.close();

        verify(mockConnection).close();
        assertThat(messageQueue.isConnected()).isFalse();
    }

    @Test
    @DisplayName("should handle IO exception during publish")
    void testPublishWithIOException() throws IOException {
        doThrow(new IOException("Network error"))
                .when(mockChannel).basicPublish(anyString(), anyString(), any(), any(byte[].class));

        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Test", Instant.now());

        assertThatThrownBy(() -> messageQueue.publishMessage(message))
                .isInstanceOf(MessagePublicationException.class)
                .hasMessageContaining("Failed to publish message");
    }
}
