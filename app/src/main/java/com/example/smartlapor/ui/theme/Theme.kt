package com.example.smartlapor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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
    MaterialTheme(
        colorScheme = EcoLightColorScheme,
        typography = Typography,
        content = content
    )
}