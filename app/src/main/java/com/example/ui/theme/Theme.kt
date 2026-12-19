package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NexoraDarkColorScheme = darkColorScheme(
    primary = NexoraPrimaryBlue,
    onPrimary = NexoraWhite,
    primaryContainer = NexoraPrimaryBlueDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = NexoraAccentCyan,
    onSecondary = NexoraMidnightBg,
    secondaryContainer = NexoraCyanDeep,
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = NexoraSuccess,
    onTertiary = NexoraMidnightBg,
    tertiaryContainer = NexoraSuccessContainer,
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = NexoraMidnightBg,
    onBackground = NexoraWhite,
    surface = NexoraSecondaryBg,
    onSurface = NexoraWhite,
    surfaceVariant = NexoraCardBg,
    onSurfaceVariant = NexoraSecondaryText,
    surfaceContainerLowest = NexoraMidnightBg,
    surfaceContainerLow = NexoraSecondaryBg,
    surfaceContainer = NexoraCardBg,
    surfaceContainerHigh = NexoraCardElevated,
    surfaceContainerHighest = Color(0xFF23324D),
    outline = NexoraBorderSubtle,
    outlineVariant = Color(0xFF1E293B),
    error = NexoraError,
    onError = NexoraWhite,
    errorContainer = NexoraErrorContainer,
    onErrorContainer = Color(0xFFFEE2E2)
)

private val NexoraLightColorScheme = lightColorScheme(
    primary = NexoraPrimaryBlue,
    onPrimary = NexoraWhite,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7),
    onSecondary = NexoraWhite,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF059669),
    onTertiary = NexoraWhite,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = NexoraLightBg,
    onBackground = NexoraLightOnBg,
    surface = NexoraLightSurface,
    onSurface = NexoraLightOnBg,
    surfaceVariant = NexoraLightSurfaceVariant,
    onSurfaceVariant = NexoraLightOnSurfaceVariant,
    surfaceContainerLowest = NexoraLightSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = NexoraLightSurface,
    surfaceContainerHigh = Color(0xFFEEF3FA),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = NexoraLightOutline,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = NexoraWhite,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val NexoraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NexoraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NexoraDarkColorScheme else NexoraLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NexoraShapes,
        content = content
    )
}
