# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep your widget classes
-keep class io.lumy.widgets.template.** { *; }

# Keep CustomWidget interface
-keep interface io.lumy.player.customwidgets.CustomWidget { *; }
-keep class * implements io.lumy.player.customwidgets.CustomWidget { *; }

# Keep Compose functions
-keep @androidx.compose.runtime.Composable class * { *; }

