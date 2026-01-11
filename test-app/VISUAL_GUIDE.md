# Widget Test Harness - Visual Guide

## 🖼️ What You'll See

When you run the `test-app` module, you'll see a split-screen interface:

```
┌─────────────────────────────────────────────┐
│                                             │
│          WIDGET PREVIEW AREA                │
│                                             │
│     (Your widget renders here full-screen)  │
│                                             │
│                                             │
│              Hello, World!                  │
│                                             │
│                                             │
│                                             │
├─────────────────────────────────────────────┤
│ Widget Test Harness                         │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ Widget Info                             │ │
│ │ Name: Hello World Widget                │ │
│ │ Version: 1.0.0                          │ │
│ │ Description: A simple hello world...    │ │
│ └─────────────────────────────────────────┘ │
│                                             │
│ ┌─────────────────────────────────────────┐ │
│ │ Configuration                           │ │
│ │                                         │ │
│ │ message: [Hello, World!           ]    │ │
│ │ backgroundColor: [#1fb0e0          ]    │ │
│ │ textColor: [#FFFFFF                ]    │ │
│ │ fontSize: [48                      ]    │ │
│ │                                         │ │
│ │ 💡 Tip: Edit MainActivity.kt to...     │ │
│ └─────────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
```

## 🎮 Interactive Controls

**Edit Configuration:**
- Tap any text field
- Type a new value
- Widget updates immediately in the preview area

**Examples to Try:**

1. **Change the message:**
   ```
   message: Testing my widget!
   ```

2. **Change colors:**
   ```
   backgroundColor: #FF5722
   textColor: #FFFFFF
   ```

3. **Change font size:**
   ```
   fontSize: 72
   ```

## 📱 Screen Rotation

Rotate the device to test different orientations:
- **Portrait** - Tall and narrow
- **Landscape** - Wide and short

Your widget should adapt gracefully to both.

## 🔄 Development Loop

```
1. Edit HelloWorldWidget.kt in Android Studio
   ↓
2. Press Ctrl+F9 (Windows/Linux) or Cmd+R (Mac)
   ↓
3. See changes instantly in the preview
   ↓
4. Repeat until satisfied
```

## 🎯 What to Test

### Layout
- Does widget fill the entire space?
- Does text center properly?
- Are margins/padding correct?

### Configuration
- Do all config options work?
- What happens with invalid values?
- Do defaults work when values are missing?

### Performance
- Is rendering smooth?
- Any lag when changing configs?
- Memory usage reasonable?

### Error Handling
- Try empty strings
- Try negative numbers
- Try very large values
- Try invalid colors (#GGGGGG)

## 🚫 What NOT to Do

- ❌ Don't upload test-app to Lumy
- ❌ Don't modify the CustomWidget interface
- ❌ Don't expect network access (unless you configure it)

## ✅ Ready to Upload

When your widget looks perfect in the test-app:

1. Build the widget APK:
   ```bash
   ./gradlew :app:assembleRelease
   ```

2. Find APK at:
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

3. Upload to Lumy via the web interface

4. Test in real Lumy environment

5. Share on GitHub! 🎉




