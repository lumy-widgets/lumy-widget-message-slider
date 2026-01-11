#!/bin/bash

echo ""
echo "========================================"
echo "  Lumy Message Slider Widget Builder"
echo "========================================"
echo ""

# Widget configuration
WIDGET_NAME="message-slider-widget"
WIDGET_VERSION="1.0.0"
WIDGET_CLASS="io.lumy.widgets.messageslider.MessageSliderWidget"

echo "[1/4] Building widget APK..."
./gradlew :test-app:assembleRelease

if [ $? -ne 0 ]; then
    echo ""
    echo "========================================"
    echo "  ERROR: Build failed!"
    echo "========================================"
    exit 1
fi

echo "[2/4] Packaging APK..."
OUTPUT_NAME="${WIDGET_NAME}-v${WIDGET_VERSION}.apk"
cp -f test-app/build/outputs/apk/release/test-app-release.apk "$OUTPUT_NAME"

if [ ! -f "$OUTPUT_NAME" ]; then
    echo "ERROR: Failed to create output APK"
    exit 1
fi

echo "[3/4] Calculating file size..."
SIZE_BYTES=$(stat -f%z "$OUTPUT_NAME" 2>/dev/null || stat -c%s "$OUTPUT_NAME" 2>/dev/null)
SIZE_KB=$((SIZE_BYTES / 1024))
SIZE_MB=$((SIZE_KB / 1024))

echo "[4/4] Generating widget info..."
echo "Widget built successfully!"

echo ""
echo "========================================"
echo "  Widget Ready for DEX Loading"
echo "========================================"
echo ""
echo "  Widget Name:  Message Slider Widget"
echo "  Version:      $WIDGET_VERSION"
echo "  File:         $OUTPUT_NAME"
echo "  Size:         ${SIZE_MB} MB (${SIZE_KB} KB)"
echo "  Main Class:   $WIDGET_CLASS"
echo "  Metadata:     widget-metadata.json"
echo ""
echo "========================================"
echo "  Testing Instructions"
echo "========================================"
echo ""
echo "To test standalone:"
echo "  1. adb install $OUTPUT_NAME"
echo "  2. Launch the app on your device"
echo ""
echo "To test DEX loading:"
echo "  1. Start a local HTTP server:"
echo "     python -m http.server 8000"
echo ""
echo "  2. Use this configuration in your playlist:"
echo "     \"customWidgetId\": \"${WIDGET_NAME}-test\""
echo "     \"customWidgetClassName\": \"$WIDGET_CLASS\""
echo "     \"customWidgetDownloadUrl\": \"http://YOUR_IP:8000/$OUTPUT_NAME\""
echo ""
echo "  3. Monitor logs:"
echo "     adb logcat | grep -i CustomWidget"
echo ""
echo "========================================"
echo "  Upload to Lumy Platform"
echo "========================================"
echo ""
echo "  1. Upload APK: $OUTPUT_NAME"
echo "  2. Fill in the upload form:"
echo "     - Widget Name: Message Slider Widget"
echo "     - Version: $WIDGET_VERSION"
echo "     - Package Name: io.lumy.widgets.messageslider"
echo "     - Main Class: $WIDGET_CLASS"
echo "     - Configuration Schema (JSON):"
echo "       > Extract from widget-metadata.json configSchema"
echo "       > Or copy the configSchema section if exists"
echo "  3. Select required permissions if needed"
echo "  4. Optional: Upload thumbnail image"
echo ""
echo "  NOTE: The widget-metadata.json file is for reference only."
echo "        Only the configSchema JSON (if defined) is needed."
echo ""

