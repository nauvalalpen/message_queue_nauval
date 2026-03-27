# RabbitMQ Message Queue System - Java Implementation

A clean, SOLID-compliant Java implementation of a RabbitMQ pub-sub notification system. This project demonstrates enterprise-grade software architecture with dependency injection, comprehensive testing, and proper error handling.

## Overview

This is a faithful Java re-implementation of a Go notification pub-sub system using RabbitMQ. The system consists of:

- **Publisher Service**: HTTP REST API that accepts notification requests and publishes them to RabbitMQ
- **Consumer Services**: Three standalone consumers (Email, SMS, FCM) that listen for messages and process them

## Architecture & Design Principles

### Clean Code Principles Applied

- **Meaningful Names**: All classes, methods, and variables clearly express intent
- **Single Responsibility**: Each class has only one reason to change
- **Small Methods**: Maximum method length ~20 lines; complex logic is extracted to helpers
- **No Magic Numbers/Strings**: All configuration values are constants or enums
- **Interfaces Over Implementations**: All major components depend on abstractions
- **Immutability**: Value objects use `final` fields and cannot be modified
- **Proper Exception Handling**: Custom exception classes, never swallow exceptions silently

### SOLID Principles

- **S**ingle Responsibility: Each class does one thing (NotificationSender, NotificationPublisher, etc.)
- **O**pen/Closed: New notification channels can be added by implementing `NotificationSender`
- **L**iskov Substitution: All `NotificationSender` implementations are interchangeable
- **I**nterface Segregation: Clients depend only on the methods they use
- **D**ependency Inversion: High-level modules depend on `MessageQueue` and `NotificationPublisher` abstractions

### Package Structure

```
src/main/java/com/messagequeue/
├── core/              # Domain models (NotificationMessage, ApiResponse)
├── producer/          # Publisher implementation (NotificationPublisher, PublisherApplication)
├── consumer/          # Consumer implementations (NotificationSender, EmailConsumerApplication)
├── queue/             # Message queue abstraction (MessageQueue, RabbitMQMessageQueue)
├── config/            # Configuration classes (ApplicationConfiguration, RabbitMQConnectionFactory)
└── exception/         # Custom exceptions (MessageQueueException, etc.)
```

## Prerequisites

- **Java 21 or higher**
- **Maven 3.6+**
- **RabbitMQ Server** (running locally or accessible via network)
- **Git** (optional, for cloning)

### Installing RabbitMQ

#### Windows

1. Install Erlang from https://www.erlang.org/downloads
2. Install RabbitMQ from https://www.rabbitmq.com/download.html
3. Start RabbitMQ: `rabbitmq-server.bat`
4. Or as a service: `rabbitmq-service install` then `rabbitmq-service start`

#### macOS

```bash
brew install rabbitmq
brew services start rabbitmq
```

#### Ubuntu/Debian

```bash
sudo apt update
sudo apt install rabbitmq-server -y
sudo systemctl start rabbitmq-server
```

## Building the Project

```bash
cd "Message Queue Bahasa Lain"
mvn clean install
```

This will:

- Compile all source code
- Run all unit tests
- Package the application

## Running the Applications

### Option 1: Using Maven

#### Start Publisher

```bash
# Linux/macOS/Git Bash
mvn exec:java -Dexec.mainClass="com.messagequeue.producer.PublisherApplication"

# Windows PowerShell
mvn 'exec:java' '-Dexec.mainClass=com.messagequeue.producer.PublisherApplication'
```

#### Start Email Consumer

```bash
# Linux/macOS/Git Bash
mvn exec:java -Dexec.mainClass="com.messagequeue.consumer.EmailConsumerApplication"

# Windows PowerShell
mvn 'exec:java' '-Dexec.mainClass=com.messagequeue.consumer.EmailConsumerApplication'
```

#### Start SMS Consumer

```bash
# Linux/macOS/Git Bash
mvn exec:java -Dexec.mainClass="com.messagequeue.consumer.SmsConsumerApplication"

# Windows PowerShell
mvn 'exec:java' '-Dexec.mainClass=com.messagequeue.consumer.SmsConsumerApplication'
```

#### Start FCM Consumer

```bash
# Linux/macOS/Git Bash
mvn exec:java -Dexec.mainClass="com.messagequeue.consumer.FcmConsumerApplication"

# Windows PowerShell
mvn 'exec:java' '-Dexec.mainClass=com.messagequeue.consumer.FcmConsumerApplication'
```

### Option 2: Using Java CLI

First, build the jar file:

```bash
mvn clean package -DskipTests
```

Then run:

```bash
java -cp "target/rabbitmq-message-queue-1.0.0.jar:target/classes:target/dependency/*" \
     com.messagequeue.producer.PublisherApplication
```

## Configuration

The application loads configuration from environment variables with sensible defaults:

| Variable        | Default                              | Purpose                        |
| --------------- | ------------------------------------ | ------------------------------ |
| `RABBITMQ_URL`  | `amqp://guest:guest@localhost:5672/` | RabbitMQ connection URL        |
| `EXCHANGE_NAME` | `notifications`                      | RabbitMQ exchange name         |
| `PORT`          | `8080`                               | HTTP server port for publisher |

### Setting Environment Variables

#### Windows (PowerShell)

```powershell
$env:RABBITMQ_URL = "amqp://guest:guest@localhost:5672/"
$env:EXCHANGE_NAME = "notifications"
$env:PORT = "8080"
```

#### macOS/Linux

```bash
export RABBITMQ_URL="amqp://guest:guest@localhost:5672/"
export EXCHANGE_NAME="notifications"
export PORT="8080"
```

## Using the Publisher API

The publisher exposes a REST API on port 8080 (configurable).

### Publish a Notification

**Endpoint**: `POST /publish`

**Request Body**:

```json
{
  "orderId": "ORDER-12345",
  "userId": "USER-67890",
  "content": "Your order has been confirmed"
}
```

**Success Response** (200):

```json
{
  "statusCode": 200,
  "message": "Message published successfully"
}
```

**Error Response** (400/500):

```json
{
  "statusCode": 400,
  "message": "Invalid request: orderId is required"
}
```

### Example Using curl

```bash
curl -X POST http://localhost:8080/publish \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-2025-001",
    "userId": "USER-123",
    "content": "Order received and will ship soon"
  }'
```

### Example Using PowerShell

```powershell
$body = @{
    orderId = "ORD-2025-001"
    userId = "USER-123"
    content = "Order received and will ship soon"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/publish" `
  -Method Post `
  -Body $body `
  -ContentType "application/json"
```

## Message Flow

```
┌─────────────┐
│   Client    │ (e.g., curl, Postman, web browser)
└──────┬──────┘
       │ HTTP POST /publish
       ▼
┌──────────────────────────┐
│  NotificationController  │ (Validates request)
└──────┬───────────────────┘
       │
       ▼
┌──────────────────────────┐
│ NotificationPublisher    │ (Business logic)
└──────┬───────────────────┘
       │
       ▼
┌──────────────────────────┐
│  RabbitMQMessageQueue    │ (Publishes to exchange)
└──────┬───────────────────┘
       │
       ▼
┌──────────────────────────────────────────────────┐
│        RabbitMQ Fanout Exchange                  │
│            (notifications)                        │
└──────────┬──────────────┬────────────┬───────────┘
           │              │            │
    ┌──────▼──┐   ┌──────▼──┐   ┌─────▼──┐
    │  email   │   │   sms   │   │  fcm   │ (Queues)
    └──────┬──┘   └──────┬──┘   └─────┬──┘
           │             │            │
    ┌──────▼──────────────────────────▼──┐
    │    Consumer Goroutines Listening    │
    │  (Running in each consumer service) │
    └──────┬──────────────────────────────┘
           │
    ┌──────▼──────────────────────────────┐
    │  EmailNotificationSender             │
    │  SmsNotificationSender               │
    │  FcmNotificationSender               │
    └──────────────────────────────────────┘
```

## Code Examples

### Publishing a Message (Programmatically)

```java
// Create configuration
ApplicationConfiguration config = new ApplicationConfiguration();

// Connect to RabbitMQ
Connection connection = RabbitMQConnectionFactory.createConnection(config.getRabbitmqUrl());
MessageQueue messageQueue = new RabbitMQMessageQueue(connection, config.getExchangeName());

// Create publisher
NotificationPublisher publisher = new DefaultNotificationPublisher(messageQueue);

// Create and publish message
NotificationMessage message = new NotificationMessage(
    "ORDER-123",
    "USER-456",
    "Your order has been shipped",
    Instant.now()
);

publisher.publish(message);
messageQueue.close();
```

### Creating a Custom Notification Sender

```java
public class SlackNotificationSender implements NotificationSender {

    @Override
    public void sendNotification(NotificationMessage message) {
        // Send to Slack API
        System.out.println("Sending to Slack: " + message.getContent());
    }

    @Override
    public String getSenderType() {
        return "SLACK";
    }
}

// Use it:
NotificationSender slackSender = new SlackNotificationSender();
NotificationConsumerManager consumer = new NotificationConsumerManager("SLACK", slackSender);
consumer.startConsuming(messageQueue);
```

## Testing

The project includes comprehensive unit tests covering:

- **Unit tests for domain models** (NotificationMessage validation)
- **Unit tests for publisher logic** (message publishing)
- **Unit tests for consumer logic** (message consumption)
- **Unit tests for configuration** (parameter validation)
- **Mocked tests for queue operations** (using Mockito)

### Running Tests

```bash
mvn test
```

### Running Specific Test Class

```bash
mvn test -Dtest=NotificationMessageTest
```

### Test Coverage

Tests are organized by package and follow the naming convention:

- `ClassName` + `Test` (e.g., `NotificationMessageTest`)
- Test methods follow: `methodName_scenario_expectedBehavior`
- Happy path, edge cases, and error scenarios are covered

Example test:

```java
@Test
@DisplayName("should create valid notification message")
void testConstructValidMessage() {
    NotificationMessage message = new NotificationMessage(
        "ORDER-123", "USER-456", "content", Instant.now()
    );

    assertThat(message.getOrderId()).isEqualTo("ORDER-123");
}
```

## Key Features

### 1. Fanout Exchange Pattern

Messages published to the exchange are delivered to all connected consumers. This allows for decoupled, parallel processing.

### 2. Manual Message Acknowledgment

Consumers only acknowledge messages after successful processing, ensuring no message is lost.

### 3. Immutable Domain Models

`NotificationMessage` and `ApiResponse` are immutable, preventing accidental modifications.

### 4. Dependency Injection

All major components are injected through constructors, making the code testable and flexible.

### 5. Comprehensive Error Handling

Custom exception hierarchy:

- `MessageQueueException` (base)
  - `RabbitMQConnectionException`
  - `MessagePublicationException`
  - `MessageConsumptionException`
  - `InvalidMessageException`

### 6. Configuration Management

Environment-based configuration with sensible defaults.

## Extending the System

### Adding a New Notification Channel

1. Create a new class implementing `NotificationSender`:

```java
public class PushNotificationSender implements NotificationSender {
    @Override
    public void sendNotification(NotificationMessage message) {
        // Implementation
    }

    @Override
    public String getSenderType() {
        return "PUSH";
    }
}
```

2. Create a new consumer application:

```java
public class PushConsumerApplication {
    public static void main(String[] args) {
        ApplicationConfiguration config = new ApplicationConfiguration();
        Connection connection = RabbitMQConnectionFactory.createConnection(config.getRabbitmqUrl());
        MessageQueue queue = new RabbitMQMessageQueue(connection, config.getExchangeName());

        NotificationSender sender = new PushNotificationSender();
        NotificationConsumerManager consumer = new NotificationConsumerManager("PUSH", sender);
        consumer.startConsuming(queue);
    }
}
```

## Troubleshooting

### "Connection refused" Error

- Ensure RabbitMQ is running: `rabbitmqctl status`
- Check the configured `RABBITMQ_URL`
- Verify network connectivity to RabbitMQ host

### "Queue already exists" Error

- This is normal; RabbitMQ is idempotent for declarative operations
- Existing queues are reused

### Message Not Being Consumed

- Ensure at least one consumer is running
- Check the exchange name matches between publisher and consumer
- Verify the consumer is connected to the queue

### Port Already in Use

- Change the `PORT` environment variable to an unused port
- Or stop the application using the port

## Performance Considerations

1. **Concurrency**: The system uses goroutine-like behavior with RabbitMQ's asynchronous consumers
2. **Scalability**: Multiple consumer instances can be run to increase throughput
3. **Reliability**: Manual acknowledgment ensures no message loss
4. **Latency**: Network latency depends on RabbitMQ connection; default is localhost (minimal latency)

## Project Dependencies

- **RabbitMQ AMQP Client** (5.18.0): Official RabbitMQ Java client
- **Spring Framework** (6.0.11): For web context (optional for enhancements)
- **Gson** (2.10.1): JSON serialization/deserialization
- **SLF4J + Logback**: Structured logging
- **JUnit 5**: Testing framework
- **Mockito**: Mocking for unit tests
- **AssertJ**: Fluent test assertions

## Licensing

This project is provided as-is for educational purposes.

## Summary

This Java implementation faithfully reproduces the Go system's functionality while applying enterprise-grade Java patterns and practices. Every class has a clear responsibility, all public APIs are properly documented, and comprehensive tests ensure code quality.

The modular architecture makes it easy to extend with new notification channels, swap implementations, or integrate with production-grade services.
