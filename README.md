# Lumy Message Slider Widget

An internal widget for the Lumy digital signage platform that displays scrolling/animated messages with support for multiple data sources.

## Features

- **Multiple Data Sources**: Manual messages, RSS feeds, JSON APIs, Firebase
- **Animation Styles**: Horizontal scroll (marquee), Vertical scroll (crawl)
- **Adjustable Speed**: 5 speed presets from very slow to very fast
- **Auto-Refresh**: Periodic updates from external sources
- **Fallback Messages**: Backup messages when external source fails
- **Customizable Appearance**: Colors, font size, background

## Use Cases

- News tickers
- Emergency alerts
- Event announcements
- Stock prices
- Weather updates
- Breaking news
- Instructions and directions
- Social media feeds

## Configuration

### Source Types

#### Manual
Provide messages directly in the configuration:

```json
{
  "sourceType": "manual",
  "messages": "[\"Welcome!\", \"Special offer today\", \"Thank you for visiting\"]"
}
```

#### RSS Feed
Fetch titles from RSS/Atom feeds:

```json
{
  "sourceType": "rss",
  "sourceUrl": "https://example.com/feed.xml",
  "refreshInterval": 300
}
```

#### JSON API
Fetch from JSON endpoint:

```json
{
  "sourceType": "json",
  "sourceUrl": "https://api.example.com/messages",
  "refreshInterval": 300
}
```

Expected JSON format:
- Array of strings: `["message 1", "message 2"]`
- Array of objects: `[{"text": "message 1"}, {"message": "message 2"}]`
- Object with array: `{"messages": ["message 1", "message 2"]}`

#### Firebase
Fetch from Firebase Realtime Database:

```json
{
  "sourceType": "firebase",
  "sourceUrl": "https://your-project.firebaseio.com/messages.json",
  "refreshInterval": 300
}
```

### Animation Styles

**Horizontal Scroll (scroll)**: Continuous left-to-right scrolling like TV news tickers  
**Vertical Scroll (vertical-scroll)**: Bottom-to-top scrolling like movie credits

### Scroll Speed

- **Very Slow**: 120 seconds per cycle
- **Slow**: 80 seconds per cycle
- **Medium**: 50 seconds per cycle (default)
- **Fast**: 30 seconds per cycle
- **Very Fast**: 15 seconds per cycle

Speed automatically adjusts based on content length.

### Appearance

- **Background Color**: Hex color or "transparent"
- **Text Color**: Hex color for text
- **Font Size**: Size in pixels (recommended: 24-96)

### Fallback Messages

Provide backup messages for when external sources fail:

```json
{
  "fallbackMessages": "[\"Service temporarily unavailable\", \"Please check back soon\"]"
}
```

## Installation

This widget is bundled in the Lumy Android app as an internal widget. No installation required!

## Usage

1. Open Lumy Dashboard
2. Navigate to Layouts → Compose Layout
3. Add a Widget zone
4. Select "Message Slider Widget" from the widget list
5. Choose source type and configure options
6. Save and deploy to your devices

## Development

### Prerequisites
- Android Studio
- Kotlin 1.9+
- Jetpack Compose

### Local Testing (Recommended)

Test the widget without needing Lumy backend:

```bash
# Open project in Android Studio
# Select 'test-app' from run configurations
# Click Run ▶️
```

The test app provides:
- ✅ Instant widget preview
- ✅ Live configuration editing
- ✅ Test different messages and sources
- ✅ No backend needed
- ✅ Works completely offline

### Building from Source

```bash
git clone https://github.com/lumy-widgets/lumy-widget-message-slider.git
cd lumy-widget-message-slider
./gradlew :app:assembleRelease
```

### Project Structure

```
lumy-widget-message-slider/
├── app/
│   └── src/main/kotlin/io/lumy/widgets/messageslider/
│       └── MessageSliderWidget.kt
├── test-app/                   ← Test harness for local development
│   └── src/main/kotlin/.../MainActivity.kt
├── widget-metadata.json
├── README.md
└── LICENSE
```

## License

MIT License - see [LICENSE](LICENSE) file for details.

## Contributing

Contributions are welcome! Please submit a Pull Request.

## Support

- **Issues**: [GitHub Issues](https://github.com/lumy-widgets/lumy-widget-message-slider/issues)
- **Lumy Documentation**: [docs.lumy.tv](https://docs.lumy.tv)
- **Email**: support@lumy.io

## Changelog

### Version 2.0.0 (2026-01-08)
- Promoted to internal widget
- Refactored to use CustomWidget interface
- Added comprehensive configuration schema
- Added multiple data sources (RSS, JSON, Firebase)
- Improved scroll performance with adaptive speed
- Open sourced under MIT license

---

Part of the [Lumy Widgets](https://github.com/lumy-widgets) collection.

