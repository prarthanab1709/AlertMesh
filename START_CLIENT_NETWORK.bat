@echo off
title AlertMesh Client - Network
cd /d "%~dp0"
if "%~1"=="" (
    echo Usage: START_CLIENT_NETWORK.bat SERVER_IP
    echo Example: START_CLIENT_NETWORK.bat 192.168.1.10
    pause
    exit /b 1
)
javac -encoding UTF-8 AlertMeshClient.java
if errorlevel 1 (
    echo Compilation failed. Install a JDK and check that javac is available.
    pause
    exit /b 1
)
java AlertMeshClient %1 5000
pause
