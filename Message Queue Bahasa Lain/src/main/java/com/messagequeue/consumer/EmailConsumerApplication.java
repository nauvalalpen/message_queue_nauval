package com.messagequeue.consumer;

import com.messagequeue.config.ConsumerConfiguration;
import com.messagequeue.config.RabbitMQConnectionFactory;
import com.messagequeue.queue.MessageQueue;
import com.messagequeue.queue.RabbitMQMessageQueue;
import com.rabbitmq.client.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Email notification consumer application.
 * Listens for messages and sends email notifications.
 */
public class EmailConsumerApplication {

    private static final Logger logger = LoggerFactory.getLogger(EmailConsumerApplication.class);
    private static final String SERVICE_NAME = "EMAIL";

    /**
     * Main entry point for the email consumer.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        try {
            ConsumerConfiguration config = new ConsumerConfiguration();
            logger.info("Starting {} Consumer with config: {}", SERVICE_NAME, config);

            // Create RabbitMQ connection
            Connection rabbitMQConnection = RabbitMQConnectionFactory.createConnection(config.getRabbitmqUrl());
            MessageQueue messageQueue = new RabbitMQMessageQueue(rabbitMQConnection, config.getExchangeName());

            // Create notification sender and consumer manager
            NotificationSender emailSender = new EmailNotificationSender();
            NotificationConsumerManager consumerManager = new NotificationConsumerManager(SERVICE_NAME, emailSender);

            // Start consuming
            consumerManager.startConsuming(messageQueue);
            logger.info("[{}] Consumer listening for messages...", SERVICE_NAME);

            // Keep the application running
            Thread.currentThread().join();
        } catch (Exception e) {
            logger.error("Fatal error in {} consumer application", SERVICE_NAME, e);
            System.exit(1);
        }
    }
}
