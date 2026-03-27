@echo off
setlocal enabledelayedexpansion

cls
echo ================================
echo Diagnostic Checks
echo ================================
echo.

REM Check Java version
echo [1] Checking Java version...
java -version
echo.

REM Check Maven version
echo [2] Checking Maven version...
mvn -version
echo.

REM Check if RabbitMQ is running
echo [3] Checking RabbitMQ status...
powershell -Command "try { $test = Invoke-WebRequest -Uri 'http://localhost:15672' -ErrorAction SilentlyContinue; if ($test.StatusCode -eq 200) { Write-Host 'RabbitMQ Management UI is running on http://localhost:15672' -ForegroundColor Green } } catch { Write-Host 'RabbitMQ Management UI not found' -ForegroundColor Yellow }; $null = New-Object System.Net.Sockets.TcpClient | ForEach-Object { $_.Connect('localhost', 5672); if ($_.Connected) { Write-Host 'RabbitMQ broker is running on localhost:5672' -ForegroundColor Green } }"
echo.

REM Check if port 8080 is in use
echo [4] Checking port 8080...
netstat -ano | findstr ":8080" | findstr "LISTENING"
if errorlevel 1 (
    echo Port 8080 is FREE (ready for Publisher)
) else (
    echo [WARNING] Port 8080 is already IN USE - see processes above.
    echo Run .\kill-port-8080.bat to clear it if you see java.exe above.
)
echo.

REM Try to start Publisher manually so we can see errors
echo [5] Attempting to start Publisher with detailed output...
echo This will help show any startup errors.
echo.
echo ================================
echo Starting Publisher...
echo ================================
echo.

cd /d "%~dp0"
mvn exec:java -Dexec.mainClass=com.messagequeue.producer.PublisherApplication

echo.
echo ================================
echo If you see errors above, here are common solutions:
echo ================================
echo.
echo ERROR: "RabbitMQ broker is not running"
echo   SOLUTION: Start RabbitMQ first in a separate terminal:
echo   PowerShell: rabbitmq-server
echo.
echo ERROR: "Address already in use: bind"
echo   SOLUTION: Port 8080 is already in use. Run:
echo   .\kill-port-8080.bat
echo.
echo ERROR: "mvn: The term 'mvn' is not recognized"
echo   SOLUTION: Maven is not in your PATH. Install Maven or add it to PATH.
echo.
echo.
pause
