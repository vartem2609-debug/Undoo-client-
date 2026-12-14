@echo off
setlocal
chcp 65001 >nul
title Undoo Client - Gradle Wrapper

set "GRADLE_VERSION=4.10.3"
set "GRADLE_HOME=%USERPROFILE%\.gradle\undoo-wrapper\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_HOME%\bin\gradle.bat"
set "ZIP_FILE=%TEMP%\gradle-%GRADLE_VERSION%-bin.zip"

if not exist "%GRADLE_EXE%" (
    echo Downloading Gradle %GRADLE_VERSION%...

    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%ZIP_FILE%'"

    if errorlevel 1 (
        echo ERROR: Gradle download failed!
        exit /b 1
    )

    powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%ZIP_FILE%' -DestinationPath '%USERPROFILE%\.gradle\undoo-wrapper' -Force"

    if errorlevel 1 (
        echo ERROR: Gradle extraction failed!
        exit /b 1
    )

    del "%ZIP_FILE%" >nul 2>&1
)

if not exist "build.gradle" (
    echo ERROR: build.gradle not found!
    exit /b 1
)

call "%GRADLE_EXE%" %*
exit /b %ERRORLEVEL%
