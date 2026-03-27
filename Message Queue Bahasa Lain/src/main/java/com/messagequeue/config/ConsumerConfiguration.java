package com.messagequeue.config;

import java.util.Objects;

/**
 * Configuration class for consumer applications.
 * Loads values from environment variables with sensible defaults.
 * Unlike ApplicationConfiguration, this does NOT include PORT since consumers
 * are background services.
 * 
 * All fields are immutable after construction.
 */
public final class ConsumerConfiguration {

    private final String rabbitmqUrl;
    private final String exchangeName;

    /**
     * Default RabbitMQ URL if not specified.
     */
    public static final String DEFAULT_RABBITMQ_URL = "amqp://localhost";

    /**
     * Default exchange name if not specified.
     */
    public static final String DEFAULT_EXCHANGE_NAME = "notifications";

    /**
     * Constructs a new ConsumerConfiguration loading values from environment.
     */
    public ConsumerConfiguration() {
        this.rabbitmqUrl = loadEnvironmentVariable("RABBITMQ_URL", DEFAULT_RABBITMQ_URL);
        this.exchangeName = loadEnvironmentVariable("EXCHANGE_NAME", DEFAULT_EXCHANGE_NAME);
    }

    /**
     * Constructs a new ConsumerConfiguration with explicit values.
     *
     * @param rabbitmqUrl  the RabbitMQ connection URL
     * @param exchangeName the RabbitMQ exchange name
     */
    public ConsumerConfiguration(String rabbitmqUrl, String exchangeName) {
        this.rabbitmqUrl = validateNotEmpty(rabbitmqUrl, "rabbitmqUrl");
        this.exchangeName = validateNotEmpty(exchangeName, "exchangeName");
    }

    /**
     * Gets the RabbitMQ connection URL.
     *
     * @return the RabbitMQ URL
     */
    public String getRabbitmqUrl() {
        return rabbitmqUrl;
    }

    /**
     * Gets the RabbitMQ exchange name.
     *
     * @return the exchange name
     */
    public String getExchangeName() {
        return exchangeName;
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
     * Validates that a string is not empty.
     *
     * @param value     the value to validate
     * @param fieldName the field name for error messages
     * @return the validated value
     * @throws IllegalArgumentException if the value is empty
     */
    private static String validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ConsumerConfiguration that = (ConsumerConfiguration) o;
        return Objects.equals(rabbitmqUrl, that.rabbitmqUrl) && Objects.equals(exchangeName, that.exchangeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rabbitmqUrl, exchangeName);
    }

    @Override
    public String toString() {
        return "ConsumerConfiguration{" +
                "rabbitmqUrl='" + rabbitmqUrl + '\'' +
                ", exchangeName='" + exchangeName + '\'' +
                '}';
    }
}
