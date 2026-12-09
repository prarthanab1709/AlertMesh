@echo off
title AlertMesh Server
cd /d "%~dp0"
echo Compiling AlertMesh...
javac -encoding UTF-8 AlertMeshServer.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Install a JDK and check that javac is available.
    pause
    exit /b 1
)
echo.
java AlertMeshServer
pause
