@echo off
setlocal
cd /d "%~dp0"
title R&C Generator - Primary Milk Cooperative Society Audit System

if exist "RCGenerator.exe" (
    start "" "RCGenerator.exe"
    exit /b
)

if exist "RCGenerator-standalone-1.0.0.jar" (
    start "" javaw -jar "RCGenerator-standalone-1.0.0.jar"
    if %ERRORLEVEL% NEQ 0 (
        echo Launching with standard java runtime...
        java -jar "RCGenerator-standalone-1.0.0.jar"
        if %ERRORLEVEL% NEQ 0 (
            echo.
            echo Error: Java Runtime Environment (JRE 17 or higher) was not found.
            echo Please install Java 17 or 21 from https://adoptium.net
            echo.
            pause
        )
    )
    exit /b
)

echo Error: Neither RCGenerator.exe nor RCGenerator-standalone-1.0.0.jar found.
pause

