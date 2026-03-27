package com.messagequeue.config;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.messagequeue.exception.RabbitMQConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.NoSuchAlgorithmException;
import java.security.KeyManagementException;
import java.util.concurrent.TimeoutException;

/**
 * Factory for creating RabbitMQ connections.
 * Encapsulates connection creation logic and error handling.
 */
public class RabbitMQConnectionFactory {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQConnectionFactory.class);

    /**
     * Creates a new RabbitMQ connection from the given URL.
     *
     * @param connectionUrl the RabbitMQ connection URL (e.g.,
     *                      amqp://guest:guest@localhost:5672/)
     * @return a new RabbitMQ connection
     * @throws RabbitMQConnectionException if connection fails
     */
    public static Connection createConnection(String connectionUrl) throws RabbitMQConnectionException {
        try {
            logger.info("Connecting to RabbitMQ at: {}", connectionUrl);

            ConnectionFactory factory = new ConnectionFactory();
            factory.setUri(connectionUrl);

            Connection connection = factory.newConnection();
            logger.info("Successfully connected to RabbitMQ");
            return connection;
        } catch (IOException | TimeoutException | IllegalArgumentException | URISyntaxException
                | NoSuchAlgorithmException | KeyManagementException e) {
            String errorMessage = "Failed to establish RabbitMQ connection: " + e.getMessage();
            logger.error(errorMessage, e);
            throw new RabbitMQConnectionException(errorMessage, e);
        }
    }

    // Prevent instantiation
    private RabbitMQConnectionFactory() {
        throw new UnsupportedOperationException("Factory class cannot be instantiated");
    }
}
