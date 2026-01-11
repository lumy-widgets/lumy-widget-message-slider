package com.lumy.widgettest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.lumy.player.customwidgets.CustomWidget
import io.lumy.widgets.messageslider.MessageSliderWidget

/**
 * Message Slider Widget Test Harness - Preview the message slider widget during development
 * 
 * This activity lets you test your widget with different configurations
 * without needing to upload to Lumy.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WidgetTestHarness()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetTestHarness() {
    // Message Slider Widget instance
    val widget = remember { MessageSliderWidget() }
    
    // Message slider configuration - test with sample messages
    var mockConfig by remember {
        mutableStateOf(mapOf(
            "sourceType" to "manual",
            "messages" to """["Welcome to Lumy!", "Breaking News: Widget system is now unified!", "Check out our new features!"]""",
            "animationStyle" to "scroll",
            "scrollSpeed" to "medium",
            "backgroundColor" to "#000000",
            "textColor" to "#FFFFFF",
            "fontSize" to "48"
        ))
    }
    
    // Dialog state
    var showConfigDialog by remember { mutableStateOf(false) }
    
    // Fullscreen widget with Edit button
    Box(modifier = Modifier.fillMaxSize()) {
        // Widget takes entire screen
        widget.RenderWidget(mockConfig)
        
        // Floating Edit button in top-right corner
        FloatingActionButton(
            onClick = { showConfigDialog = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit Configuration"
            )
        }
    }
    
    // Configuration dialog
    if (showConfigDialog) {
        Dialog(
            onDismissRequest = { showConfigDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.85f),
                shape = MaterialTheme.shapes.large,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Configuration panel (scrollable)
                    ConfigurationPanel(
                        widget = widget,
                        mockConfig = mockConfig,
                        onConfigChange = { mockConfig = it },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    
                    // OK button at bottom
                    Button(
                        onClick = { showConfigDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
fun ConfigurationPanel(
    widget: CustomWidget,
    mockConfig: Map<String, String>,
    onConfigChange: (Map<String, String>) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Widget Test Harness",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Widget metadata
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Widget Info",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text("Name: ${widget.getName()}")
                Text("Version: ${widget.getVersion()}")
                Text("Description: ${widget.getDescription() ?: "N/A"}")
                
                val permissions = widget.getRequiredPermissions()
                if (permissions.isNotEmpty()) {
                    Text("Permissions: ${permissions.joinToString(", ")}")
                }
            }
        }
        
        // Configuration editor
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Configuration",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Text(
                    text = "Edit the values below to test different configurations:",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Dynamic config fields
                mockConfig.forEach { (key, value) ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { newValue ->
                            onConfigChange(mockConfig.toMutableMap().apply {
                                put(key, newValue)
                            })
                        },
                        label = { Text(key) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = false
                    )
                }
                
                // Instructions
                Text(
                    text = "💡 Tip: Edit MainActivity.kt to change the widget class or add more config options.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}




