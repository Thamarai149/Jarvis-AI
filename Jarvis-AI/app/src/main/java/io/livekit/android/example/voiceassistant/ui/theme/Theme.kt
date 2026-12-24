package io.livekit.android.example.voiceassistant.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val IronManColorScheme = darkColorScheme(
    primary = IronRed,
    onPrimary = Color.White,
    primaryContainer = IronRedDark,
    onPrimaryContainer = IronGold,
    secondary = IronGold,
    onSecondary = Color(0xFF1C1302),
    tertiary = ArcCyan,
    onTertiary = Color(0xFF001F24),
    background = SuitObsidian,
    onBackground = Color(0xFFF5EFE6),
    surface = SuitSurface,
    onSurface = Color(0xFFF5EFE6),
    surfaceVariant = Color(0xFF211113),
    onSurfaceVariant = Color(0xFFD6C3A5),
    outline = SuitOutline,
)

@Composable
fun LiveKitVoiceAssistantExampleTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = IronManColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
