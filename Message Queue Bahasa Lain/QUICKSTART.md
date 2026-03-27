# Running the RabbitMQ Message Queue System

## Quick Start Guide

### Prerequisites

- Java 21 installed and in PATH
- Maven 3.6+ installed and in PATH
- RabbitMQ Server running (see below)
- Port 8080 available for the Publisher

### Step 1: Start RabbitMQ

Open a **new PowerShell terminal** and run:

```powershell
rabbitmq-server
```

You should see output like:

```
RabbitMQ 3.x.x...
Starting RabbitMQ 3.x.x...
... started TCP listener on [::]:5672
```

**Leave this terminal open** while testing.

### Step 2: Start All Services

Run the batch script:

```cmd
.\run-all.bat
```

This will start:

- **Publisher** on port 8080 (REST API)
- **Email Consumer** (listens to RabbitMQ)
- **SMS Consumer** (listens to RabbitMQ)
- **FCM Consumer** (listens to RabbitMQ)

Each service opens in its own window, showing logs in real-time.

### Step 3: Send Test Messages

In a **new PowerShell or CMD terminal**, run:

```cmd
.\test-publish.bat
```

This interactive script lets you:

1. Send a single test message
2. Send 5 test messages automatically
3. Send custom messages (enter your own Order ID, User ID, Content)

### Observing Logs

You will see logs in multiple windows:

**Publisher Window:**

```
2026-03-27 21:30:55 INFO  PublisherApplication - Starting Publisher Application with config...
2026-03-27 21:30:56 INFO  PublisherApplication - HTTP Server started on port 8080
```

**Consumer Windows** (Email, SMS, FCM):

```
2026-03-27 21:31:00 INFO  EmailNotificationSender - [EMAIL] Sending notification to user: USER-001 for order: TEST-001
2026-03-27 21:31:00 DEBUG EmailNotificationSender - [EMAIL] Content: Single test message
```

## Troubleshooting

### Publisher Not Responding ("Unable to connect to the remote server")

If you see this error when sending test messages, the Publisher service likely failed to start.

**Solution: Run the diagnostic script**

```cmd
.\diagnose.bat
```

This will:

1. Check Java version
2. Check Maven version
3. Verify RabbitMQ is running
4. Check if port 8080 is free
5. Attempt to start the Publisher manually

**If Publisher still won't start:**

1. Run just the Publisher in its own terminal to see error messages:

   ```cmd
   .\start-publisher-only.bat
   ```

2. Common errors you might see:

   **Error: "RabbitMQ broker is not running"**

   ```
   ERROR - Failed to establish RabbitMQ connection
   SOLUTION: Start RabbitMQ in PowerShell:
   rabbitmq-server
   ```

   **Error: "Address already in use: bind"**

   ```
   Caused by: java.net.BindException: Address already in use
   SOLUTION: Port 8080 is in use. Run:
   .\kill-port-8080.bat
   Then try again.
   ```

   **Error: "mvn command not found"**

   ```
   SOLUTION: Maven is not installed or not in PATH
   Install Maven from: https://maven.apache.org/
   ```

### Port 8080 Already in Use

If you see an error like:

```
Caused by: java.net.BindException: Address already in use: bind
```

This means another process is using port 8080. Run:

```cmd
.\kill-port-8080.bat
```

Then try again with `.\run-all.bat`.

### RabbitMQ Connection Failed

If you see:

```
ERROR - Failed to establish RabbitMQ connection: NOT_ALLOWED - vhost not found
```

Make sure RabbitMQ is running. Check in a new PowerShell:

```powershell
rabbitmqctl status
```

If it's not running, start it:

```powershell
rabbitmq-server
```

### No Logs Appearing

1. Check that all 4 windows are open (Publisher + 3 Consumers)
2. Check that RabbitMQ is running (check the RabbitMQ terminal)
3. Try sending a test message again with `.\test-publish.bat`

## Manual Testing with curl/PowerShell

### Using PowerShell

```powershell
$body = @{
    orderId = "ORD-2025-001"
    userId = "USER-123"
    content = "Your order has been processed"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/publish" `
  -Method Post `
  -Body $body `
  -ContentType "application/json"

$response | ConvertTo-Json
```

### Using curl (Git Bash)

```bash
curl -X POST http://localhost:8080/publish \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-2025-001",
    "userId": "USER-123",
    "content": "Your order has been processed"
  }'
```

## System Architecture

```
┌─────────────────────┐
│   Your Test Script  │
│  (test-publish.bat) │
└──────────┬──────────┘
           │ HTTP POST
           ▼
┌─────────────────────┐
│     Publisher       │ (Port 8080)
│  Receives request   │
│  Publishes to queue │
└──────────┬──────────┘
           │ RabbitMQ Exchange
           │ (fanout)
           ├─────────┬─────────┬─────────┐
           ▼         ▼         ▼         ▼
        ┌────┐   ┌────┐   ┌────┐   ┌────┐
        │Email│  │SMS │  │FCM │  │Queue│
        │Queue│  │Queue│  │Queue│  │...  │
        └────┬┘   └────┬┘   └────┬┘  └────┘
           │         │         │
           ▼         ▼         ▼
      ┌────────┐ ┌────────┐ ┌────────┐
      │ Email  │ │  SMS   │ │  FCM   │
      │Consumer│ │Consumer│ │Consumer│
      │(Logs)  │ │(Logs)  │ │(Logs)  │
      └────────┘ └────────┘ └────────┘
```

## What Happens When You Send a Message

1. **Test script sends HTTP POST** → Publisher on port 8080
2. **Publisher validates** message (contains orderId, userId, content)
3. **Publisher publishes** message to RabbitMQ exchange
4. **RabbitMQ fanout** delivers message to all 3 consumer queues
5. **All 3 consumers** receive the message simultaneously
6. **Each consumer shows logs** in its own window:
   - Email: "Sending notification to user..."
   - SMS: "Sending SMS notification..."
   - FCM: "Sending push notification..."

## Closing Everything

1. Close the test window (if still open)
2. Close the Publisher window
3. Close each Consumer window
4. Close the RabbitMQ window

Or press Ctrl+C in any window to stop that service.

## Key Files

- `run-all.bat` - Start Publisher + all Consumers
- `test-publish.bat` - Send test messages and see responses
- `start-publisher-only.bat` - Start ONLY Publisher (shows error messages if it fails)
- `diagnose.bat` - Check Java, Maven, RabbitMQ, and Port 8080 status
- `kill-port-8080.bat` - Free up port 8080 if already in use
- `README.md` - Full project documentation
- `QUICKSTART.md` - This file (Quick reference guide)
