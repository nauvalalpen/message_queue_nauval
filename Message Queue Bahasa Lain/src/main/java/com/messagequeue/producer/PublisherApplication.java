package com.messagequeue.producer;

import com.messagequeue.config.ApplicationConfiguration;
import com.messagequeue.config.RabbitMQConnectionFactory;
import com.messagequeue.queue.MessageQueue;
import com.messagequeue.queue.RabbitMQMessageQueue;
import com.rabbitmq.client.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.Scanner;

/**
 * Publisher application entry point.
 * Sets up the HTTP server with an endpoint for publishing messages to RabbitMQ.
 */
@EnableWebMvc
public class PublisherApplication {

    private static final Logger logger = LoggerFactory.getLogger(PublisherApplication.class);

    /**
     * Main entry point for the publisher application.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        try {
            ApplicationConfiguration config = new ApplicationConfiguration();
            logger.info("Starting Publisher Application with config: {}", config);

            // Create RabbitMQ connection
            Connection rabbitMQConnection = RabbitMQConnectionFactory.createConnection(config.getRabbitmqUrl());
            MessageQueue messageQueue = new RabbitMQMessageQueue(rabbitMQConnection, config.getExchangeName());

            // Create publisher and controller
            NotificationPublisher publisher = new DefaultNotificationPublisher(messageQueue);
            NotificationController controller = new NotificationController(publisher);

            // Start simple HTTP server on configured port
            HttpServerRunner httpServer = new HttpServerRunner(controller, config.getPort());
            httpServer.start();

            logger.info("Publisher running on port {}", config.getPort());
            logger.info("Send POST requests to http://localhost:{}/publish", config.getPort());

            // Keep the application running
            Scanner scanner = new Scanner(System.in);
            logger.info("Press Enter to shutdown...");
            scanner.nextLine();

            httpServer.stop();
            messageQueue.close();
            logger.info("Publisher shutdown gracefully");
        } catch (Exception e) {
            logger.error("Fatal error in publisher application", e);
            System.exit(1);
        }
    }
}
