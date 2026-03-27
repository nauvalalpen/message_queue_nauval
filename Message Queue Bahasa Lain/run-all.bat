@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

cls
echo ================================
echo RabbitMQ Message Queue System
echo ================================
echo.

REM Configuration
set PUBLISHER_PORT=8080

echo IMPORTANT: Make sure RabbitMQ is running in a separate terminal!
echo To start RabbitMQ, open PowerShell and run:
echo   rabbitmq-server
echo.
echo This script will start:
echo   - Publisher on port %PUBLISHER_PORT% (handles HTTP POST requests)
echo   - Email Consumer (listens to RabbitMQ)
echo   - SMS Consumer (listens to RabbitMQ)
echo   - FCM Consumer (listens to RabbitMQ)
echo.
echo Press ENTER to continue...
pause

echo.
echo ================================
echo Starting Publisher on port %PUBLISHER_PORT%...
echo ================================
start "Publisher-8080" cmd /k "title Publisher-8080 && set PORT=%PUBLISHER_PORT% && mvn exec:java -Dexec.mainClass=com.messagequeue.producer.PublisherApplication"

timeout /t 5

echo.
echo ================================
echo Starting Email Consumer...
echo ================================
start "Consumer-Email" cmd /k "title Consumer-Email && mvn exec:java -Dexec.mainClass=com.messagequeue.consumer.EmailConsumerApplication"

timeout /t 3

echo.
echo ================================
echo Starting SMS Consumer...
echo ================================
start "Consumer-SMS" cmd /k "title Consumer-SMS && mvn exec:java -Dexec.mainClass=com.messagequeue.consumer.SmsConsumerApplication"

timeout /t 3

echo.
echo ================================
echo Starting FCM Consumer...
echo ================================
start "Consumer-FCM" cmd /k "title Consumer-FCM && mvn exec:java -Dexec.mainClass=com.messagequeue.consumer.FcmConsumerApplication"

echo.
echo ================================
echo All services started!
echo ================================
echo.
echo PUBLISHER URL: http://localhost:%PUBLISHER_PORT%/publish
echo.
echo Test with PowerShell:
echo   $body = @{ orderId='TEST-001'; userId='USER-001'; content='Test message' } ^| ConvertTo-Json
echo   Invoke-RestMethod -Uri 'http://localhost:%PUBLISHER_PORT%/publish' -Method Post -Body $body -ContentType 'application/json'
echo.
echo Or use: .\test-publish.bat
echo.
echo Check each window for logs from Publisher and all Consumers.
echo.
pause
