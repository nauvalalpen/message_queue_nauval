@echo off
setlocal enabledelayedexpansion

cls
echo ================================
echo Start Publisher Standalone
echo ================================
echo.
echo This will start ONLY the Publisher so you can see any error messages.
echo Make sure RabbitMQ is running in another terminal first!
echo.
echo Press ENTER to start...
pause

echo.
echo Starting Publisher with full output visible...
echo If this fails, you'll see the error message above.
echo.
echo ================================
echo.

cd /d "%~dp0"
mvn exec:java -Dexec.mainClass=com.messagequeue.producer.PublisherApplication

echo.
echo ================================
echo Publisher stopped or encountered an error.
echo ================================
echo.
pause
