package com.messagequeue.config;

import java.util.Objects;

/**
 * Configuration class for the message queue application.
 * Loads values from environment variables with sensible defaults.
 * 
 * All fields are immutable after construction.
 */
public final class ApplicationConfiguration {

    private final String rabbitmqUrl;
    private final String exchangeName;
    private final int port;

    /**
     * Default RabbitMQ URL if not specified.
     */
    public static final String DEFAULT_RABBITMQ_URL = "amqp://localhost";

    /**
     * Default exchange name if not specified.
     */
    public static final String DEFAULT_EXCHANGE_NAME = "notifications";

    /**
     * Default port if not specified.
     */
    public static final int DEFAULT_PORT = 8080;

    /**
     * Constructs a new ApplicationConfiguration loading values from environment.
     */
    public ApplicationConfiguration() {
        this.rabbitmqUrl = loadEnvironmentVariable("RABBITMQ_URL", DEFAULT_RABBITMQ_URL);
        this.exchangeName = loadEnvironmentVariable("EXCHANGE_NAME", DEFAULT_EXCHANGE_NAME);
        this.port = loadIntEnvironmentVariable("PORT", DEFAULT_PORT);
    }

    /**
     * Constructs a new ApplicationConfiguration with explicit values.
     *
     * @param rabbitmqUrl  the RabbitMQ connection URL
     * @param exchangeName the RabbitMQ exchange name
     * @param port         the HTTP server port
     */
    public ApplicationConfiguration(String rabbitmqUrl, String exchangeName, int port) {
        this.rabbitmqUrl = validateNotEmpty(rabbitmqUrl, "rabbitmqUrl");
        this.exchangeName = validateNotEmpty(exchangeName, "exchangeName");
        this.port = validatePort(port);
    }

    /**
     * Loads a string environment variable with a default value.
     *
     * @param variableName the environment variable name
     * @param defaultValue the default value if not set
     * @return the environment variable value or default
     */
    private static String loadEnvironmentVariable(String variableName, String defaultValue) {
        String value = System.getenv(variableName);
        return value != null && !value.trim().isEmpty() ? value.trim() : defaultValue;
    }

    /**
     * Loads an integer environment variable with a default value.
     *
     * @param variableName the environment variable name
     * @param defaultValue the default value if not set
     * @return the environment variable value or default
     */
    private static int loadIntEnvironmentVariable(String variableName, int defaultValue) {
        String value = System.getenv(variableName);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            System.err.println("Invalid port number: " + value + ", using default: " + defaultValue);
            return defaultValue;
        }
    }

    /**
     * Validates that a string is not empty.
     *
     * @param value     the value to validate
     * @param fieldName the field name for error messages
     * @return the validated value
     * @throws IllegalArgumentException if value is null or empty
     */
    private static String validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or empty");
        }
        return value.trim();
    }

    /**
     * Validates that a port number is valid.
     *
     * @param port the port to validate
     * @return the validated port
     * @throws IllegalArgumentException if port is invalid
     */
    private static int validatePort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("port must be between 1 and 65535, got: " + port);
        }
        return port;
    }

    /**
     * Returns the RabbitMQ connection URL.
     *
     * @return the RabbitMQ URL
     */
    public String getRabbitmqUrl() {
        return rabbitmqUrl;
    }

    /**
     * Returns the RabbitMQ exchange name.
     *
     * @return the exchange name
     */
    public String getExchangeName() {
        return exchangeName;
    }

    /**
     * Returns the HTTP server port.
     *
     * @return the port
     */
    public int getPort() {
        return port;
    }

    @Override
    public String toString() {
        return "ApplicationConfiguration{"
                + "rabbitmqUrl='" + rabbitmqUrl + '\''
                + ", exchangeName='" + exchangeName + '\''
                + ", port=" + port
                + '}';
    }
}
