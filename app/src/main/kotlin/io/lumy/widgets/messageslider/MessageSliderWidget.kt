package io.lumy.widgets.messageslider

import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.lumy.player.customwidgets.CustomWidget
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection

private const val TAG = "MessageSliderWidget"

class MessageSliderWidget : CustomWidget {
    override fun getName() = "Message Slider Widget"

    override fun getVersion() = "2.0.0"

    override fun getDescription() = "Display scrolling/animated messages with multiple data sources"

    override fun getCategory() = "internal"

    override fun getConfigSchema() = """{
        "type": "object",
        "properties": {
            "sourceType": {
                "type": "string",
                "title": "Source Type",
                "default": "manual",
                "enum": ["manual", "rss", "json", "firebase"],
                "enumLabels": ["Manual Messages", "RSS Feed", "JSON API", "Firebase"]
            },
            "sourceUrl": {
                "type": "string",
                "title": "Source URL",
                "description": "URL for RSS, JSON, or Firebase source",
                "format": "url"
            },
            "refreshInterval": {
                "type": "integer",
                "title": "Refresh Interval (seconds)",
                "default": 300,
                "minimum": 30,
                "maximum": 3600
            },
            "messages": {
                "type": "string",
                "title": "Messages (JSON Array)",
                "description": "JSON array of messages for manual source"
            },
            "fallbackMessages": {
                "type": "string",
                "title": "Fallback Messages (JSON Array)",
                "description": "Messages to show when external source fails"
            },
            "animationStyle": {
                "type": "string",
                "title": "Animation Style",
                "default": "scroll",
                "enum": ["scroll", "vertical-scroll"],
                "enumLabels": ["Horizontal Scroll", "Vertical Scroll"]
            },
            "scrollSpeed": {
                "type": "string",
                "title": "Scroll Speed",
                "default": "medium",
                "enum": ["very_slow", "slow", "medium", "fast", "very_fast"],
                "enumLabels": ["Very Slow", "Slow", "Medium", "Fast", "Very Fast"]
            },
            "backgroundColor": {
                "type": "string",
                "title": "Background Color",
                "format": "color",
                "default": "#000000"
            },
            "textColor": {
                "type": "string",
                "title": "Text Color",
                "format": "color",
                "default": "#FFFFFF"
            },
            "fontSize": {
                "type": "string",
                "title": "Font Size (pixels)",
                "default": "48",
                "pattern": "^[0-9]+$"
            }
        }
    }"""

    override fun getRequiredPermissions() = listOf("android.permission.INTERNET")

    @Composable
    override fun RenderWidget(config: Map<String, String>) {
        val parsedConfig = remember(config) { parseMessageSliderConfig(config) }
        var messages by remember { mutableStateOf(parsedConfig.messages) }

        val concatenatedMessage = remember(messages) {
            if (messages.isNotEmpty()) {
                messages
                    .map { it.replace("\n", " ").replace("\r", " ").trim() }
                    .joinToString("   •   ")
            } else {
                "No messages available"
            }
        }

        // Fetch from external sources
        LaunchedEffect(parsedConfig.sourceType, parsedConfig.sourceUrl) {
            if (parsedConfig.sourceType != "manual" && !parsedConfig.sourceUrl.isNullOrEmpty()) {
                while (true) {
                    try {
                        val fetchedMessages = fetchMessagesFromSource(parsedConfig.sourceType, parsedConfig.sourceUrl)
                        if (fetchedMessages.isNotEmpty()) {
                            messages = fetchedMessages
                        } else if (parsedConfig.fallbackMessages.isNotEmpty()) {
                            messages = parsedConfig.fallbackMessages
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to fetch messages: ${e.message}", e)
                        if (parsedConfig.fallbackMessages.isNotEmpty()) {
                            messages = parsedConfig.fallbackMessages
                        }
                    }
                    delay(parsedConfig.refreshInterval * 1000L)
                }
            }
        }

        val backgroundColor = remember(parsedConfig.backgroundColor) {
            parseColor(parsedConfig.backgroundColor) ?: Color.Black
        }
        val textColor = remember(parsedConfig.textColor) {
            parseColor(parsedConfig.textColor) ?: Color.White
        }
        val fontSize = remember(parsedConfig.fontSize) {
            parsedConfig.fontSize?.toFloatOrNull() ?: 48f
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (backgroundColor != Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(backgroundColor)
                )
            }

            if (messages.isNotEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    key(concatenatedMessage) {
                        when (parsedConfig.animationStyle) {
                            "vertical-scroll" -> {
                                VerticalScrollingText(
                                    message = concatenatedMessage,
                                    textColor = textColor,
                                    fontSize = fontSize,
                                    scrollSpeed = parsedConfig.scrollSpeed
                                )
                            }
                            else -> {
                                MarqueeText(
                                    message = concatenatedMessage,
                                    textColor = textColor,
                                    fontSize = fontSize,
                                    scrollSpeed = parsedConfig.scrollSpeed
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No messages available",
                        fontSize = 24.sp,
                        color = textColor.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    @Composable
    private fun MarqueeText(
        message: String,
        textColor: Color,
        fontSize: Float,
        scrollSpeed: String = "medium"
    ) {
        val separator = "   •   "
        val repeatedMessage = List(4) { message }.joinToString(separator)

        val configuration = LocalConfiguration.current
        val screenWidthDp = configuration.screenWidthDp.dp

        val density = LocalDensity.current
        val textMeasurer = rememberTextMeasurer()

        val textWidth = remember(message, fontSize) {
            val measured = textMeasurer.measure(
                text = message + separator,
                style = TextStyle(
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            with(density) { measured.size.width.toDp() }
        }

        val calculatedDuration = remember(scrollSpeed, textWidth, screenWidthDp) {
            calculateScrollDuration(scrollSpeed, textWidth.value, screenWidthDp.value)
        }

        val infiniteTransition = rememberInfiniteTransition(label = "marquee")
        val offsetX by infiniteTransition.animateFloat(
            initialValue = screenWidthDp.value,
            targetValue = -textWidth.value,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = calculatedDuration * 1000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "marquee_offset"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = repeatedMessage,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                lineHeight = fontSize.sp,
                overflow = TextOverflow.Visible,
                modifier = Modifier
                    .offset(x = offsetX.dp)
                    .wrapContentWidth(unbounded = true)
                    .wrapContentHeight(unbounded = false)
            )
        }
    }

    @Composable
    private fun VerticalScrollingText(
        message: String,
        textColor: Color,
        fontSize: Float,
        scrollSpeed: String = "medium"
    ) {
        val separator = "\n\n   •   •   •   \n\n"
        val repeatedMessage = List(4) { message }.joinToString(separator)

        val configuration = LocalConfiguration.current
        val screenHeightDp = configuration.screenHeightDp.dp

        val density = LocalDensity.current
        val textMeasurer = rememberTextMeasurer()

        val textHeight = remember(message, fontSize) {
            val measured = textMeasurer.measure(
                text = message + separator,
                style = TextStyle(
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            )
            with(density) { measured.size.height.toDp() }
        }

        val calculatedDuration = remember(scrollSpeed, textHeight, screenHeightDp) {
            calculateScrollDuration(scrollSpeed, textHeight.value, screenHeightDp.value)
        }

        val infiniteTransition = rememberInfiniteTransition(label = "vertical_scroll")
        val offsetY by infiniteTransition.animateFloat(
            initialValue = screenHeightDp.value,
            targetValue = -textHeight.value,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = calculatedDuration * 1000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "vertical_scroll_offset"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = repeatedMessage,
                fontSize = fontSize.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                textAlign = TextAlign.Center,
                softWrap = true,
                lineHeight = (fontSize * 1.2f).sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = offsetY.dp)
                    .padding(horizontal = 32.dp)
                    .wrapContentHeight(unbounded = true)
            )
        }
    }

    private fun calculateScrollDuration(
        scrollSpeed: String,
        textWidth: Float,
        areaWidth: Float
    ): Int {
        val baseDurations = mapOf(
            "very_slow" to 120,
            "slow" to 80,
            "medium" to 50,
            "fast" to 30,
            "very_fast" to 15
        )

        val baseDuration = baseDurations[scrollSpeed] ?: 50
        val textToAreaRatio = textWidth / areaWidth

        val adjustmentFactor = if (textToAreaRatio > 10) {
            (textToAreaRatio * 0.8f).coerceIn(1.0f, 30.0f)
        } else {
            kotlin.math.sqrt(textToAreaRatio).coerceIn(0.5f, 5.0f)
        }

        return (baseDuration * adjustmentFactor).toInt().coerceIn(5, 1800)
    }

    private data class MessageSliderConfig(
        val sourceType: String = "manual",
        val sourceUrl: String? = null,
        val refreshInterval: Int = 300,
        val messages: List<String> = emptyList(),
        val fallbackMessages: List<String> = emptyList(),
        val animationStyle: String = "scroll",
        val scrollSpeed: String = "medium",
        val backgroundColor: String = "#000000",
        val textColor: String = "#FFFFFF",
        val fontSize: String? = "48"
    )

    private fun parseMessageSliderConfig(config: Map<String, String>): MessageSliderConfig {
        val messages = config["messages"]?.let { messagesStr ->
            try {
                val jsonArray = JSONArray(messagesStr)
                List(jsonArray.length()) { i -> jsonArray.getString(i) }.filter { it.isNotBlank() }
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()

        val fallbackMessages = config["fallbackMessages"]?.let { messagesStr ->
            try {
                val jsonArray = JSONArray(messagesStr)
                List(jsonArray.length()) { i -> jsonArray.getString(i) }.filter { it.isNotBlank() }
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()

        val sourceType = config["sourceType"] ?: "manual"
        val initialMessages = if (sourceType == "manual") {
            messages.ifEmpty { fallbackMessages.ifEmpty { listOf("No messages configured") } }
        } else {
            fallbackMessages.ifEmpty { listOf("Loading...") }
        }

        return MessageSliderConfig(
            sourceType = sourceType,
            sourceUrl = config["sourceUrl"],
            refreshInterval = config["refreshInterval"]?.toIntOrNull() ?: 300,
            messages = initialMessages,
            fallbackMessages = fallbackMessages,
            animationStyle = config["animationStyle"] ?: "scroll",
            scrollSpeed = config["scrollSpeed"] ?: "medium",
            backgroundColor = config["backgroundColor"] ?: "#000000",
            textColor = config["textColor"] ?: "#FFFFFF",
            fontSize = config["fontSize"] ?: "48"
        )
    }

    private suspend fun fetchMessagesFromSource(sourceType: String, sourceUrl: String): List<String> {
        return when (sourceType) {
            "rss" -> fetchFromRSS(sourceUrl)
            "json" -> fetchFromJSON(sourceUrl)
            "firebase" -> fetchFromFirebase(sourceUrl)
            else -> emptyList()
        }
    }

    private suspend fun fetchFromRSS(url: String): List<String> {
        return withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) Lumy Digital Signage")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val content = connection.inputStream.bufferedReader().use { it.readText() }
                val messages = mutableListOf<String>()

                val titleRegex = Regex("<title[^>]*>\\s*(?:<!\\[CDATA\\[)?([^<]+?)(?:\\]\\]>)?\\s*</title>", RegexOption.IGNORE_CASE)
                val matches = titleRegex.findAll(content)

                var count = 0
                matches.forEach { match ->
                    val title = match.groupValues[1].trim()
                        .replace("&amp;", "&")
                        .replace("&lt;", "<")
                        .replace("&gt;", ">")
                        .replace("&quot;", "\"")
                        .replace("&#39;", "'")
                        .replace("\n", " ")
                        .replace("\\s+".toRegex(), " ")

                    if (title.isNotBlank() && count > 0) {
                        messages.add(title)
                    }
                    count++
                }

                messages
            } catch (e: Exception) {
                Log.e(TAG, "RSS fetch error: ${e.message}", e)
                emptyList()
            }
        }
    }

    private suspend fun fetchFromJSON(url: String): List<String> {
        return withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                val content = connection.inputStream.bufferedReader().use { it.readText() }

                val messages = mutableListOf<String>()
                try {
                    val jsonArray = JSONArray(content)
                    for (i in 0 until jsonArray.length()) {
                        try {
                            messages.add(jsonArray.getString(i))
                        } catch (e: Exception) {
                            val jsonObject = jsonArray.getJSONObject(i)
                            val message = jsonObject.optString("text")
                                ?: jsonObject.optString("message")
                                ?: jsonObject.optString("content")
                            if (message.isNotBlank()) messages.add(message)
                        }
                    }
                } catch (e: Exception) {
                    // Try as object
                    val jsonObject = JSONObject(content)
                    val arrayKeys = listOf("messages", "data", "items", "results")
                    for (key in arrayKeys) {
                        if (jsonObject.has(key)) {
                            val jsonArray = jsonObject.getJSONArray(key)
                            for (i in 0 until jsonArray.length()) {
                                try {
                                    messages.add(jsonArray.getString(i))
                                } catch (e2: Exception) {
                                    // Handle object items
                                }
                            }
                            break
                        }
                    }
                }
                messages
            } catch (e: Exception) {
                Log.e(TAG, "JSON fetch error: ${e.message}", e)
                emptyList()
            }
        }
    }

    private suspend fun fetchFromFirebase(path: String): List<String> {
        try {
            val url = if (path.endsWith(".json")) path else "$path.json"
            val content = URL(url).readText()
            val messages = mutableListOf<String>()

            try {
                val jsonArray = JSONArray(content)
                for (i in 0 until jsonArray.length()) {
                    try {
                        messages.add(jsonArray.getString(i))
                    } catch (e: Exception) {
                        // Handle object
                    }
                }
            } catch (e: Exception) {
                val jsonObject = JSONObject(content)
                jsonObject.keys().forEach { key ->
                    val value = jsonObject.optString(key)
                    if (value.isNotBlank()) messages.add(value)
                }
            }
            return messages
        } catch (e: Exception) {
            return emptyList()
        }
    }

    private fun parseColor(colorString: String?): Color? {
        if (colorString.isNullOrEmpty()) return null
        return try {
            when {
                colorString.startsWith("#") -> {
                    Color(android.graphics.Color.parseColor(colorString))
                }
                colorString.lowercase() == "transparent" -> Color.Transparent
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}

