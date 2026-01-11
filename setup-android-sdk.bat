@echo off
REM Helper script to create local.properties file
REM This script attempts to find Android SDK automatically

echo.
echo ========================================
echo   Android SDK Setup Helper
echo ========================================
echo.

REM Check if local.properties already exists
if exist local.properties (
    echo local.properties already exists!
    echo.
    choice /C YN /M "Do you want to overwrite it"
    if errorlevel 2 goto :end
    if errorlevel 1 goto :continue
)

:continue

REM Try to find Android SDK in common locations
set SDK_PATH=

REM Check ANDROID_HOME environment variable
if defined ANDROID_HOME (
    set SDK_PATH=%ANDROID_HOME%
    echo Found ANDROID_HOME: %ANDROID_HOME%
    goto :create
)

REM Check default Windows location
set DEFAULT_PATH=%LOCALAPPDATA%\Android\Sdk
if exist "%DEFAULT_PATH%" (
    set SDK_PATH=%DEFAULT_PATH%
    echo Found SDK at default location: %DEFAULT_PATH%
    goto :create
)

REM Check Program Files
set PF_PATH=%ProgramFiles%\Android\Android Studio\sdk
if exist "%PF_PATH%" (
    set SDK_PATH=%PF_PATH%
    echo Found SDK at: %PF_PATH%
    goto :create
)

REM If not found, ask user
echo Android SDK not found automatically.
echo.
set /p SDK_PATH="Please enter your Android SDK path: "

:create
if "%SDK_PATH%"=="" (
    echo ERROR: SDK path is empty!
    goto :end
)

REM Escape backslashes for Gradle
set SDK_PATH_ESCAPED=%SDK_PATH:\=\\%

REM Create local.properties
(
    echo ## This file must *NOT* be checked into Version Control Systems,
    echo ## as it contains information specific to your local configuration.
    echo ##
    echo ## Location of the SDK. This is only used by Gradle.
    echo sdk.dir=%SDK_PATH_ESCAPED%
) > local.properties

echo.
echo ========================================
echo   local.properties created!
echo ========================================
echo.
echo SDK Path: %SDK_PATH%
echo File: local.properties
echo.
echo You can now build your widget!
echo.

:end

