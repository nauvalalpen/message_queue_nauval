# Architecture & Design Patterns Documentation

## Overview

This document explains the architectural decisions, design patterns, and principles applied in this Java message queue implementation.

---

## Architectural Patterns

### 1. Publish-Subscribe Pattern (Fanout Exchange)

**What**: A messaging pattern where publishers send messages to an exchange, and multiple consumers receive all published messages.

**Why**:

- Decouples message producers from consumers
- Allows multiple independent services to process the same message
- Enables horizontal scaling (add more consumers without changing producer)

**Implementation**:

- `MessageQueue` interface abstracts the pub-sub mechanism
- `RabbitMQMessageQueue` implements using RabbitMQ's fanout exchange
- Publisher calls `publishMessage()`, consumers call `startConsuming()`

```
Publisher → MessageQueue → RabbitMQ Exchange → Multiple Consumers
```

### 2. Repository Pattern

**What**: Abstracts data access logic behind a uniform interface.

**Why**:

- Allows swapping RabbitMQ for another message broker without changing business logic
- Makes testing easier (can mock the repository)
- Centralizes message queue configuration and error handling

**Implementation**:

- `MessageQueue` interface is the repository contract
- `RabbitMQMessageQueue` is the concrete repository
- Similar to the Go implementation which used interfaces

### 3. Factory Pattern

**What**: Encapsulates object creation logic.

**Why**:

- Centralizes RabbitMQ connection creation
- Handles connection failures uniformly
- Makes configuration changes easier

**Implementation**:

- `RabbitMQConnectionFactory`: Static factory for creating connections
- Handles URI parsing, timeout management, exception wrapping

### 4. Dependency Injection

**What**: Dependencies are provided to classes rather than created internally.

**Why**:

- Makes classes testable (inject mocks)
- Reduces coupling between classes
- Makes dependencies explicit in constructor signatures

**Implementation**:

- Constructor-based injection throughout
- Example: `DefaultNotificationPublisher(MessageQueue queue)`
- No setters (promotes immutability)
- No service locator or global state

### 5. Strategy Pattern

**What**: Defines a family of algorithms (notification senders) that can be selected at runtime.

**Why**:

- Each notification channel (Email, SMS, FCM) has its own strategy
- New channels can be added without modifying existing code (Open/Closed Principle)
- Strategies are interchangeable

**Implementation**:

- `NotificationSender` interface defines the strategy contract
- `EmailNotificationSender`, `SmsNotificationSender`, `FcmNotificationSender` are concrete strategies
- `NotificationConsumerManager` accepts any `NotificationSender` at construction

### 6. Observer Pattern

**What**: Objects (consumers) register to receive notifications when events occur.

**Why**:

- RabbitMQ consumer callbacks need a clean way to process messages
- Keeps message queue logic separate from business logic

**Implementation**:

- `MessageConsumer` callback interface
- `RabbitMQMessageQueue.startConsuming()` accepts a `MessageConsumer`
- `NotificationConsumerManager` implements `MessageConsumer`
- When message arrives, `onMessageReceived()` is called

---

## SOLID Principles Application

### Single Responsibility Principle (SRP)

Each class has one reason to change:

```
NotificationMessage          → Change if message structure changes
NotificationPublisher        → Change if publishing logic changes
EmailNotificationSender      → Change if email sending logic changes
ApplicationConfiguration      → Change if config source changes
RabbitMQMessageQueue         → Change if message queue impl changes
NotificationController       → Change if HTTP API changes
```

### Open/Closed Principle (OCP)

Classes are open for extension, closed for modification:

```java
// To add a new notification channel (e.g., Slack):
// 1. Create new class implementing NotificationSender
public class SlackNotificationSender implements NotificationSender {
    @Override
    public void sendNotification(NotificationMessage message) {
        // Send to Slack
    }

    @Override
    public String getSenderType() {
        return "SLACK";
    }
}

// 2. Create runner using existing NotificationConsumerManager
// No changes needed to existing classes!
NotificationConsumerManager consumer = new NotificationConsumerManager("SLACK", new SlackNotificationSender());
consumer.startConsuming(messageQueue);
```

### Liskov Substitution Principle (LSP)

All `NotificationSender` implementations are properly substitutable:

```java
NotificationSender sender;

// Can be any implementation without code knowing the difference
sender = new EmailNotificationSender();      // ✅ Works
sender = new SmsNotificationSender();        // ✅ Works
sender = new FcmNotificationSender();        // ✅ Works
sender = new SlackNotificationSender();      // ✅ Works (if added)

// Consumer manager works with any sender
NotificationConsumerManager manager = new NotificationConsumerManager("SERVICE", sender);
```

### Interface Segregation Principle (ISP)

Clients depend only on methods they use:

```java
// MessageQueue interface - consumer only needs these methods:
public interface MessageQueue {
    void publishMessage(NotificationMessage message);
    void startConsuming(String serviceName, MessageConsumer consumer);
    void close();
    boolean isConnected();
}

// MessageConsumer callback interface - queue only needs these:
public interface MessageConsumer {
    void onMessageReceived(NotificationMessage message);
    void onError(Exception exception);
}

// NotificationSender interface - consumer manager only needs these:
public interface NotificationSender {
    void sendNotification(NotificationMessage message);
    String getSenderType();
}
```

No unnecessary methods that clients don't use.

### Dependency Inversion Principle (DIP)

High-level modules depend on abstractions, not concrete implementations:

```java
// ✅ GOOD - depends on abstraction
public class DefaultNotificationPublisher implements NotificationPublisher {
    private final MessageQueue messageQueue;  // Depends on interface

    public DefaultNotificationPublisher(MessageQueue messageQueue) {
        this.messageQueue = messageQueue;
    }
}

// ❌ BAD - would depend on concrete class
public class DefaultNotificationPublisher {
    private final RabbitMQMessageQueue messageQueue;  // Tight coupling!
}
```

---

## Clean Code Practices

### 1. Meaningful Names

Every class, method, and variable name clearly expresses intent:

```java
// ✅ GOOD
public class NotificationMessage { ... }
public void publishMessage(NotificationMessage message) { ... }
private String exchangeName;

// ❌ BAD
public class Message { ... }
public void publish(Message m) { ... }
private String name;
```

### 2. Methods Stay Small

All methods are under 20 lines, extracting helpers when needed:

```java
// ✅ Each method has single focus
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
            publishToExchange(channel, message);
        } finally {
            safeCloseChannel(channel);
        }
    } catch (IOException | TimeoutException e) {
        throw new MessagePublicationException("Failed to publish message", e);
    }
}

// Helper methods extracted for single responsibility
private void declareExchange(Channel channel) throws IOException { ... }
private void publishToExchange(Channel channel, NotificationMessage message) { ... }
private void safeCloseChannel(Channel channel) { ... }
```

### 3. Immutability

Value objects are immutable:

```java
public final class NotificationMessage {
    private final String orderId;      // final
    private final String userId;       // final
    private final String content;      // final
    private final Instant timestamp;   // final

    // No setters - state is fixed after construction
    public NotificationMessage(String orderId, String userId,
                               String content, Instant timestamp) {
        this.orderId = validateNotEmpty(orderId, "orderId");
        this.userId = validateNotEmpty(userId, "userId");
        this.content = validateNotEmpty(content, "content");
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    // Only getters provided
    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    // ...
}
```

### 4. No Magic Numbers or Strings

All constants are named:

```java
// ✅ GOOD
private static final String DEFAULT_RABBITMQ_URL = "amqp://guest:guest@localhost:5672/";
private static final String EXCHANGE_TYPE = "fanout";
private static final int DEFAULT_PORT = 8080;

// ❌ BAD
public String url = "amqp://guest:guest@localhost:5672/";
return result.getStatusCode() == 200;  // What does 200 mean?
```

### 5. Input Validation

Guard clauses at method boundaries:

```java
@Override
public void publish(NotificationMessage message) throws MessagePublicationException {
    Objects.requireNonNull(message, "message must not be null");
    // Implementation follows...
}

private static String validateNotEmpty(String value, String fieldName) {
    if (value == null || value.trim().isEmpty()) {
        throw new IllegalArgumentException(fieldName + " must not be null or empty");
    }
    return value.trim();
}
```

### 6. Exception Handling

Never silently swallow exceptions:

```java
// ✅ GOOD - Exception is logged and re-thrown with context
try {
    Channel channel = connection.createChannel();
    // ...
} catch (IOException | TimeoutException e) {
    throw new MessagePublicationException("Failed to publish message: " + e.getMessage(), e);
}

// ❌ BAD - Silent failure
try {
    // critical code
} catch (Exception e) {
    // ignore
}
```

---

## Error Handling Strategy

### Exception Hierarchy

```
Throwable
  └── Exception
        └── MessageQueueException (our custom base)
              ├── RabbitMQConnectionException
              ├── MessagePublicationException
              ├── MessageConsumptionException
              └── InvalidMessageException
```

**Benefits**:

- Specific exceptions for different failure scenarios
- Callers can handle specific cases differently
- Clear indication of error origin

### Error Recovery

1. **Connection Errors**: Wrapped in `RabbitMQConnectionException`
2. **Publication Errors**: Wrapped in `MessagePublicationException`
3. **Consumption Errors**: Handled via `MessageConsumer.onError()` callback
4. **Validation Errors**: `InvalidMessageException`

Example:

```java
try {
    publisher.publish(message);
} catch (MessagePublicationException e) {
    logger.error("Failed to publish", e);
    // Retry logic could go here
    return new ApiResponse(500, "Message publishing failed");
}
```

---

## Concurrency & Thread Safety

### Design Decisions

1. **Stateless Publishing**: Each publish creates its own channel → safe for concurrent publishes
2. **RabbitMQ's Async Consumers**: Don't block the main thread, handle concurrency via goroutine-like model
3. **Volatile State**: `closed` flag is volatile for safe visibility across threads
4. **No Shared Mutable State**: Configuration is immutable after creation

### Thread Safety

```java
private volatile boolean closed;  // Safe visibility across threads

@Override
public void publishMessage(NotificationMessage message) throws MessagePublicationException {
    if (closed) {  // Safe read of volatileclosed
        throw new MessagePublicationException("MessageQueue is closed");
    }
    // ...
}
```

---

## Testing Strategy

### Unit Testing Approach

1. **Isolated Functionality**: Test one class at a time
2. **Mock Dependencies**: Use Mockito to mock external dependencies
3. **Comprehensive Scenarios**: Happy path + edge cases + errors

### Example Test Structure

```java
@ExtendWith(MockitoExtension.class)
class DefaultNotificationPublisherTest {

    @Mock
    private MessageQueue mockMessageQueue;

    private DefaultNotificationPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new DefaultNotificationPublisher(mockMessageQueue);
    }

    @Test
    @DisplayName("should publish message to queue")
    void testPublishMessage() throws MessagePublicationException {
        // Arrange
        NotificationMessage message = new NotificationMessage("ORD-123", "USR-456", "Content", Instant.now());

        // Act
        publisher.publish(message);

        // Assert
        verify(mockMessageQueue, times(1)).publishMessage(message);
    }

    @Test
    @DisplayName("should reject null message")
    void testPublishNullMessage() {
        assertThatThrownBy(() -> publisher.publish(null))
                .isInstanceOf(NullPointerException.class);
    }
}
```

---

## Component Interactions

### Publisher Flow

```
HTTP Request
    ↓
NotificationController (validates)
    ↓
NotificationPublisher (business logic)
    ↓
MessageQueue (RabbitMQMessageQueue)
    ↓
RabbitMQ Exchange (fanout)
    ↓
Queues bound to exchange
```

### Consumer Flow

```
RabbitMQ Queue
    ↓
MessageQueue.startConsuming() (async listener)
    ↓
MessageConsumer callback (onMessageReceived)
    ↓
NotificationConsumerManager (orchestrates)
    ↓
NotificationSender (EmailSender/SmsSender/FcmSender)
```

---

## Extensibility

### Adding a New Notification Channel

1. Implement `NotificationSender`:

```java
public class WebhookNotificationSender implements NotificationSender {
    @Override
    public void sendNotification(NotificationMessage message) {
        // Send via webhook
    }

    @Override
    public String getSenderType() {
        return "WEBHOOK";
    }
}
```

2. Create consumer application:

```java
public class WebhookConsumerApplication {
    public static void main(String[] args) {
        // ... setup ...
        NotificationSender sender = new WebhookNotificationSender();
        NotificationConsumerManager consumer = new NotificationConsumerManager("WEBHOOK", sender);
        consumer.startConsuming(messageQueue);
    }
}
```

**No changes to existing code!** (Open/Closed Principle)

### Swapping Message Queue Implementation

To use a different queue (e.g., Kafka):

1. Implement `MessageQueue` interface:

```java
public class KafkaMessageQueue implements MessageQueue {
    // Kafka implementation
}
```

2. Update factory or configuration to use it:

```java
MessageQueue messageQueue = new KafkaMessageQueue(config);
```

**No changes to publisher/consumer code!** (Dependency Inversion)

---

## Conclusion

This implementation demonstrates how to build scalable, maintainable systems by:

1. ✅ Applying design patterns appropriately
2. ✅ Following SOLID principles rigorously
3. ✅ Writing clean, readable code
4. ✅ Ensuring comprehensive test coverage
5. ✅ Enabling easy extensibility without modification

The result is production-quality code that is easy to understand, test, modify, and extend.
