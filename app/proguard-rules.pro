# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep CustomWidget interface and all implementations
-keep interface io.lumy.player.customwidgets.CustomWidget { *; }
-keep class * implements io.lumy.player.customwidgets.CustomWidget { *; }

# Keep Compose functions
-keep @androidx.compose.runtime.Composable class * { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# Keep widget constructors (needed for reflection in DEX loading)
-keepclassmembers class * implements io.lumy.player.customwidgets.CustomWidget {
    public <init>();
}

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }
-keepattributes RuntimeVisibleAnnotations
-keepattributes Signature
-keepattributes *Annotation*

