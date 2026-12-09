@echo off
title AlertMesh Client - Local
cd /d "%~dp0"
echo Compiling AlertMesh client...
javac -encoding UTF-8 AlertMeshClient.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Install a JDK and check that javac is available.
    pause
    exit /b 1
)
echo.
java AlertMeshClient 127.0.0.1 5000
pause
