package com.messagequeue.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ApplicationConfiguration Test Suite")
class ApplicationConfigurationTest {

    @Test
    @DisplayName("should create configuration with explicit values")
    void testConstructWithExplicitValues() {
        String url = "amqp://user:pass@localhost:5672/";
        String exchange = "my-exchange";
        int port = 9000;

        ApplicationConfiguration config = new ApplicationConfiguration(url, exchange, port);

        assertThat(config.getRabbitmqUrl()).isEqualTo(url);
        assertThat(config.getExchangeName()).isEqualTo(exchange);
        assertThat(config.getPort()).isEqualTo(port);
    }

    @Test
    @DisplayName("should reject null RabbitMQ URL")
    void testNullRabbitMQUrl() {
        assertThatThrownBy(() -> new ApplicationConfiguration(null, "exchange", 8080))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rabbitmqUrl");
    }

    @Test
    @DisplayName("should reject empty exchange name")
    void testEmptyExchangeName() {
        assertThatThrownBy(() -> new ApplicationConfiguration("amqp://localhost", "", 8080))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exchangeName");
    }

    @Test
    @DisplayName("should reject invalid port (too low)")
    void testInvalidPortTooLow() {
        assertThatThrownBy(() -> new ApplicationConfiguration("amqp://localhost", "exchange", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("port");
    }

    @Test
    @DisplayName("should reject invalid port (too high)")
    void testInvalidPortTooHigh() {
        assertThatThrownBy(() -> new ApplicationConfiguration("amqp://localhost", "exchange", 70000))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("port");
    }

    @Test
    @DisplayName("should accept valid port range")
    void testValidPorts() {
        ApplicationConfiguration config1 = new ApplicationConfiguration("amqp://localhost", "ex", 1);
        assertThat(config1.getPort()).isEqualTo(1);

        ApplicationConfiguration config2 = new ApplicationConfiguration("amqp://localhost", "ex", 65535);
        assertThat(config2.getPort()).isEqualTo(65535);
    }

    @Test
    @DisplayName("should use default values when constructed with no args")
    void testDefaultValues() {
        ApplicationConfiguration config = new ApplicationConfiguration();

        assertThat(config.getRabbitmqUrl()).isNotNull();
        assertThat(config.getExchangeName()).isNotNull();
        assertThat(config.getPort()).isGreaterThan(0);
    }
}
