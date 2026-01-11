#!/bin/bash

# Helper script to create local.properties file
# This script attempts to find Android SDK automatically

echo ""
echo "========================================"
echo "  Android SDK Setup Helper"
echo "========================================"
echo ""

# Check if local.properties already exists
if [ -f "local.properties" ]; then
    echo "local.properties already exists!"
    read -p "Do you want to overwrite it? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 0
    fi
fi

# Try to find Android SDK
SDK_PATH=""

# Check ANDROID_HOME environment variable
if [ -n "$ANDROID_HOME" ]; then
    SDK_PATH="$ANDROID_HOME"
    echo "Found ANDROID_HOME: $ANDROID_HOME"
elif [ -n "$ANDROID_SDK_ROOT" ]; then
    SDK_PATH="$ANDROID_SDK_ROOT"
    echo "Found ANDROID_SDK_ROOT: $ANDROID_SDK_ROOT"
# Check default macOS location
elif [ -d "$HOME/Library/Android/sdk" ]; then
    SDK_PATH="$HOME/Library/Android/sdk"
    echo "Found SDK at default macOS location: $SDK_PATH"
# Check default Linux location
elif [ -d "$HOME/Android/Sdk" ]; then
    SDK_PATH="$HOME/Android/Sdk"
    echo "Found SDK at default Linux location: $SDK_PATH"
else
    # If not found, ask user
    echo "Android SDK not found automatically."
    echo ""
    read -p "Please enter your Android SDK path: " SDK_PATH
fi

if [ -z "$SDK_PATH" ]; then
    echo "ERROR: SDK path is empty!"
    exit 1
fi

# Create local.properties
cat > local.properties << EOF
## This file must *NOT* be checked into Version Control Systems,
## as it contains information specific to your local configuration.
##
## Location of the SDK. This is only used by Gradle.
sdk.dir=$SDK_PATH
EOF

echo ""
echo "========================================"
echo "  local.properties created!"
echo "========================================"
echo ""
echo "SDK Path: $SDK_PATH"
echo "File: local.properties"
echo ""
echo "You can now build your widget!"
echo ""

