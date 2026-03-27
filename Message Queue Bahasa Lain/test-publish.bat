@echo off
setlocal enabledelayedexpansion

cls
echo ================================
echo Test Publisher API
echo ================================
echo.

set PUBLISHER_URL=http://localhost:8080/publish
set COUNT=1

:menu
echo.
echo Select Test Option:
echo 1. Send single test message
echo 2. Send 5 test messages (with delays)
echo 3. Send custom message
echo 4. Exit
echo.
set /p CHOICE="Enter choice (1-4): "

if "%CHOICE%"=="1" goto send_single
if "%CHOICE%"=="2" goto send_multiple
if "%CHOICE%"=="3" goto send_custom
if "%CHOICE%"=="4" goto end
echo Invalid choice!
goto menu

:send_single
cls
echo.
echo Sending a test message to %PUBLISHER_URL%
echo.
powershell -Command ^
  "$body = @{ orderId='TEST-001'; userId='USER-001'; content='Single test message' } | ConvertTo-Json; " ^
  "$response = Invoke-RestMethod -Uri '%PUBLISHER_URL%' -Method Post -Body $body -ContentType 'application/json'; " ^
  "Write-Host 'Response: ' -ForegroundColor Green; Write-Host ($response | ConvertTo-Json) -ForegroundColor Cyan"
echo.
echo Message sent! Check the consumer windows for logs.
pause
goto menu

:send_multiple
cls
echo.
echo Sending 5 test messages...
echo.
for /l %%i in (1,1,5) do (
  echo Sending message %%i of 5...
  powershell -Command ^
    "$orderId='TEST-00%%i'; " ^
    "$userId='USER-00%%i'; " ^
    "$body = @{ orderId=$orderId; userId=$userId; content='Test message %%i' } | ConvertTo-Json; " ^
    "$response = Invoke-RestMethod -Uri '%PUBLISHER_URL%' -Method Post -Body $body -ContentType 'application/json'; " ^
    "Write-Host 'Message %%i Response: ' -ForegroundColor Green; Write-Host ($response | ConvertTo-Json) -ForegroundColor Cyan"
  timeout /t 2
)
echo.
echo All messages sent! Check the consumer windows for logs.
pause
goto menu

:send_custom
cls
echo.
set /p ORDERID="Enter Order ID (e.g., ORD-2025-001): "
set /p USERID="Enter User ID (e.g., USER-123): "
set /p CONTENT="Enter Message Content: "

echo.
echo Sending custom message to %PUBLISHER_URL%
echo   Order ID: %ORDERID%
echo   User ID: %USERID%
echo   Content: %CONTENT%
echo.

powershell -Command ^
  "$body = @{ orderId='%ORDERID%'; userId='%USERID%'; content='%CONTENT%' } | ConvertTo-Json; " ^
  "$response = Invoke-RestMethod -Uri '%PUBLISHER_URL%' -Method Post -Body $body -ContentType 'application/json'; " ^
  "Write-Host 'Response: ' -ForegroundColor Green; Write-Host ($response | ConvertTo-Json) -ForegroundColor Cyan"

echo.
echo Message sent! Check the consumer windows for logs.
pause
goto menu

:end
echo.
echo Test script ended.
exit /b 0
