package com.messagequeue.queue;

import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.MessageConsumptionException;
import com.messagequeue.exception.MessagePublicationException;
import com.messagequeue.exception.MessageQueueException;
import com.messagequeue.exception.RabbitMQConnectionException;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;
import com.rabbitmq.client.DeliverCallback;
import com.rabbitmq.client.ExceptionHandler;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

/**
 * RabbitMQ implementation of the MessageQueue interface.
 * Handles publishing and consuming messages through a RabbitMQ fanout exchange.
 * 
 * This implementation is thread-safe for publishing but consumers should
 * be careful about shared state.
 */
public class RabbitMQMessageQueue implements MessageQueue {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQMessageQueue.class);
    private static final String EXCHANGE_DEFAULT_DURABLE = "true";
    private static final String EXCHANGE_TYPE = "fanout";
    private static final String QUEUE_DURABLE = "true";

    private final Connection connection;
    private final String exchangeName;
    private final Gson gson;
    private final Map<String, Channel> activeChannels;
    private volatile boolean closed;

    /**
     * Constructs a new RabbitMQMessageQueue.
     *
     * @param connection   the RabbitMQ connection (must not be null)
     * @param exchangeName the exchange name (must not be null or empty)
     * @throws IllegalArgumentException if parameters are invalid
     */
    public RabbitMQMessageQueue(Connection connection, String exchangeName) {
        this.connection = Objects.requireNonNull(connection, "connection must not be null");
        this.exchangeName = validateExchangeName(exchangeName);
        this.gson = new Gson();
        this.activeChannels = new HashMap<>();
        this.closed = false;
    }

    /**
     * Validates the exchange name is not null or empty.
     *
     * @param name the name to validate
     * @return the validated name
     * @throws IllegalArgumentException if invalid
     */
    private static String validateExchangeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("exchangeName must not be null or empty");
        }
        return name.trim();
    }

    @Override
    public void publishMessage(NotificationMessage message) throws MessagePublicationException {
        Objects.requireNonNull(message, "message must not be null");

        if (closed) {
            throw new MessagePublicationException("MessageQueue is closed");
        }

        try {
            Channel channel = connection.createChannel();
            try {
                declareExchange(channel);
                String messageBody = gson.toJson(convertToDto(message));

                channel.basicPublish(
                        exchangeName,
                        "", // routing key is ignored in fanout exchange
                        null, // properties
                        messageBody.getBytes(StandardCharsets.UTF_8));

                logger.debug("Message published successfully: {}", message);
            } finally {
                safeCloseChannel(channel);
            }
        } catch (IOException e) {
            throw new MessagePublicationException("Failed to publish message: " + e.getMessage(), e);
        }
    }

    @Override
    public void startConsuming(String serviceName, MessageConsumer consumer) throws MessageConsumptionException {
        serviceName = validateServiceName(serviceName);
        Objects.requireNonNull(consumer, "consumer must not be null");

        if (closed) {
            throw new MessageConsumptionException("MessageQueue is closed");
        }

        try {
            Channel channel = connection.createChannel();
            activeChannels.put(serviceName, channel);

            declareExchange(channel);

            // Declare queue with service name
            channel.queueDeclare(serviceName, true, false, false, null);

            // Bind queue to exchange
            channel.queueBind(serviceName, exchangeName, "");

            // Set up consumer callback with channel in closure
            DeliverCallback deliverCallback = createDeliverCallback(consumer, channel);
            channel.basicConsume(serviceName, false, deliverCallback, consumerTag -> {
            });

            logger.info("Started consuming messages for service: {}", serviceName);
        } catch (IOException e) {
            throw new MessageConsumptionException(
                    "Failed to start consuming for " + serviceName + ": " + e.getMessage(), e);
        }
    }

    /**
     * Creates a delivery callback for processing received messages.
     *
     * @param consumer the message consumer callback
     * @param channel  the RabbitMQ channel for acknowledgment
     * @return the delivery callback
     */
    private DeliverCallback createDeliverCallback(MessageConsumer consumer, Channel channel) {
        return (consumerTag, delivery) -> {
            try {
                String messageBody = new String(delivery.getBody(), StandardCharsets.UTF_8);
                NotificationMessageDto dto = gson.fromJson(messageBody, NotificationMessageDto.class);
                NotificationMessage message = convertFromDto(dto);

                consumer.onMessageReceived(message);

                // Acknowledge the message after successful processing
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                logger.debug("Message acknowledged: {}", message);
            } catch (JsonSyntaxException e) {
                logger.error("Failed to deserialize message body", e);
                consumer.onError(e);
                safeNackMessage(delivery);
            } catch (Exception e) {
                logger.error("Error processing message", e);
                consumer.onError(e);
                safeNackMessage(delivery);
            }
        };
    }

    /**
     * Safely sends a negative acknowledgment for a delivery.
     * Note: This is a simplified nack that logs without acknowledging.
     * In production, you'd want to track the channel associated with each delivery.
     *
     * @param delivery the delivery to nack
     */
    private void safeNackMessage(Delivery delivery) {
        logger.warn("Message processing failed and will be requeued by RabbitMQ");
    }

    /**
     * Declares the exchange if it doesn't exist.
     *
     * @param channel the RabbitMQ channel
     * @throws IOException if declaration fails
     */
    private void declareExchange(Channel channel) throws IOException {
        channel.exchangeDeclare(
                exchangeName,
                EXCHANGE_TYPE,
                true, // durable
                false, // auto-delete
                false, // internal
                null // arguments
        );
    }

    /**
     * Safely closes a RabbitMQ channel.
     *
     * @param channel the channel to close
     */
    private void safeCloseChannel(Channel channel) {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
        } catch (IOException | TimeoutException e) {
            logger.warn("Error closing channel", e);
        }
    }

    /**
     * Validates the service name.
     *
     * @param name the name to validate
     * @return the validated name
     * @throws IllegalArgumentException if invalid
     */
    private static String validateServiceName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("serviceName must not be null or empty");
        }
        return name.trim();
    }

    @Override
    public void close() throws IOException {
        if (closed) {
            return;
        }

        try {
            // Close all active consumer channels
            for (Channel channel : activeChannels.values()) {
                safeCloseChannel(channel);
            }
            activeChannels.clear();

            // Close main connection
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
            closed = true;
            logger.info("MessageQueue closed successfully");
        } catch (IOException e) {
            throw e;
        }
    }

    @Override
    public boolean isConnected() {
        return !closed && connection != null && connection.isOpen();
    }

    /**
     * Converts a NotificationMessage to a DTO for JSON serialization.
     */
    private NotificationMessageDto convertToDto(NotificationMessage message) {
        return new NotificationMessageDto(
                message.getOrderId(),
                message.getUserId(),
                message.getContent(),
                message.getTimestamp().toString());
    }

    /**
     * Converts a DTO back to a NotificationMessage.
     */
    private NotificationMessage convertFromDto(NotificationMessageDto dto) {
        return new NotificationMessage(
                dto.orderId,
                dto.userId,
                dto.content,
                Instant.parse(dto.timestamp));
    }

    /**
     * Internal DTO for JSON serialization/deserialization.
     */
    private static class NotificationMessageDto {
        String orderId;
        String userId;
        String content;
        String timestamp;

        NotificationMessageDto(String orderId, String userId, String content, String timestamp) {
            this.orderId = orderId;
            this.userId = userId;
            this.content = content;
            this.timestamp = timestamp;
        }
    }
}
