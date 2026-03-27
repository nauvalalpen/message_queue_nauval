@echo off
setlocal enabledelayedexpansion

cls
echo ================================
echo Kill Process on Port 8080
echo ================================
echo.
echo This script will kill any process using port 8080
echo.

REM Find and kill process on port 8080
echo Finding processes on port 8080...
echo.

REM Check if netstat command is available
netstat -ano | findstr ":8080" >nul 2>&1
if errorlevel 1 (
    echo No process found on port 8080
) else (
    echo Processes found on port 8080:
    echo.
    netstat -ano | findstr ":8080"
    echo.
    
    REM Extract PID and kill it
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080"') do (
        echo Killing process PID %%a...
        taskkill /PID %%a /F 2>nul
    )
    
    timeout /t 2
    
    echo.
    echo Done! Port 8080 should now be free.
)

echo.
echo You can now run: .\run-all.bat
echo.
pause
