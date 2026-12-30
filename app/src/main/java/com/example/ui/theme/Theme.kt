package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = IslamicGreen,
    onPrimary = Color.White,
    primaryContainer = IslamicGreenLight,
    onPrimaryContainer = Color.White,
    secondary = IslamicGreenLight,
    onSecondary = Color.White,
    secondaryContainer = GreenPillBg,
    onSecondaryContainer = GreenPillText,
    tertiary = IslamicGold,
    onTertiary = TextInk,
    tertiaryContainer = IslamicGoldContainer,
    onTertiaryContainer = IslamicGoldDark,
    background = MintBackground,
    onBackground = TextInk,
    surface = SurfaceWhite,
    onSurface = TextInk,
    surfaceVariant = MintBackground,
    onSurfaceVariant = TextMuted,
    outline = BorderLine,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedBg,
    onErrorContainer = DangerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = IslamicGreenLight,
    onPrimary = Color.White,
    primaryContainer = IslamicGreenDark,
    onPrimaryContainer = Color.White,
    secondary = IslamicGold,
    onSecondary = TextInk,
    secondaryContainer = Color(0xFF1E3A2F),
    onSecondaryContainer = Color(0xFFA3E5C8),
    tertiary = IslamicGold,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF3B2E05),
    onTertiaryContainer = IslamicGold,
    background = Color(0xFF0D1F18),
    onBackground = Color(0xFFE8F2EC),
    surface = Color(0xFF142C23),
    onSurface = Color(0xFFE8F2EC),
    surfaceVariant = Color(0xFF1B382D),
    onSurfaceVariant = Color(0xFFA1B3AA),
    outline = Color(0xFF2E4E40),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = (if (darkTheme) Color(0xFF043828) else IslamicGreen).toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
