
@echo off
chcp 65001 >nul
title Undoo Client Builder

echo ==========================
echo     Undoo Client Builder
echo ==========================

if not exist gradlew.bat (
    echo ERROR: gradlew.bat not found!
    pause
    exit /b
)

call gradlew.bat clean build

if errorlevel 1 (
    echo.
    echo BUILD FAILED!
    pause
    exit /b
)

echo.
echo BUILD SUCCESS!
echo JAR находится в папке:
echo build\libs\
pause
