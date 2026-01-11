package io.lumy.player.customwidgets

import androidx.compose.runtime.Composable

/**
 * Interface that all custom widgets must implement.
 * This interface defines the contract between the custom widget and the main app.
 */
interface CustomWidget {
    /**
     * Get the widget name.
     * @return User-friendly name of the widget
     */
    fun getName(): String
    
    /**
     * Get the widget version.
     * @return Version string (e.g., "1.0.0")
     */
    fun getVersion(): String
    
    /**
     * Get the widget description (optional).
     * @return Description of what the widget does, or null
     */
    fun getDescription(): String? = null
    
    /**
     * Get the widget category (optional).
     * @return "internal" for bundled widgets, "custom" for user widgets (default)
     */
    fun getCategory(): String = "custom"
    
    /**
     * Get the configuration schema (optional).
     * Returns a JSON schema describing configuration options.
     * @return JSON schema string, or null if no configuration needed
     */
    fun getConfigSchema(): String? = null
    
    /**
     * Get required Android permissions (optional).
     * @return List of permission strings (e.g., android.permission.CAMERA)
     */
    fun getRequiredPermissions(): List<String> = emptyList()
    
    /**
     * Render the widget using Jetpack Compose.
     * This is called by the main app to display your widget.
     * 
     * @param config Configuration map with user-provided values
     */
    @Composable
    fun RenderWidget(config: Map<String, String>)
}

