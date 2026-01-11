# Widget Test Harness

This is a standalone preview app for testing your custom widget during development.

## Purpose

This app lets you:
- See your widget rendered in real-time
- Test different configuration values
- Debug issues during development
- Iterate quickly without uploading to Lumy

## Usage

1. **Run this module** (select `test-app` from run configurations)
2. **Modify `MainActivity.kt`** to point to your widget class
3. **Update mock config** to match your widget's schema
4. **Test and iterate** until your widget works perfectly

## Important

- This module is **for development only**
- **Do NOT** upload this as a widget to Lumy
- Only the `app/` module should be built and uploaded as an APK

## Modifying for Your Widget

Edit `src/main/kotlin/com/lumy/widgettest/MainActivity.kt`:

```kotlin
// Change this line to your widget:
val widget = remember { YourCustomWidget() }

// Update config to match your schema:
var mockConfig by remember {
    mutableStateOf(mapOf(
        "yourConfigKey1" to "value1",
        "yourConfigKey2" to "value2"
    ))
}
```

That's it! Your widget will now render in the preview app.




