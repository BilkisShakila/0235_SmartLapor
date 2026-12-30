package com.example.smartlapor.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val EcoLightColorScheme = lightColorScheme(
    primary = ForestGreenDark,
    onPrimary = PureWhite,
    primaryContainer = SageSurface,
    onPrimaryContainer = ForestGreenDark,
    secondary = ForestGreenPrimary,
    onSecondary = PureWhite,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SageSurface,
    onSurfaceVariant = TextSecondary,
    outline = SageBorder,
    error = StatusRejectedText
)

@Composable
fun SmartLaporTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = EcoLightColorScheme,
        typography = Typography,
        content = content
    )
}