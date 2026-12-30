package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Dark-only TikTok color scheme — never provide a lightColorScheme or dynamic colors
private val TikTokScheme = darkColorScheme(
    primary = TikTokColors.Rose,
    onPrimary = TikTokColors.TextPrimary,
    primaryContainer = TikTokColors.Rose.copy(alpha = 0.18f),
    onPrimaryContainer = TikTokColors.TextPrimary,
    secondary = TikTokColors.Cyan,
    onSecondary = TikTokColors.Canvas,
    secondaryContainer = TikTokColors.Cyan.copy(alpha = 0.16f),
    onSecondaryContainer = TikTokColors.Cyan,
    tertiary = TikTokColors.Cyan,
    onTertiary = TikTokColors.Canvas,
    background = TikTokColors.Canvas,
    onBackground = TikTokColors.TextPrimary,
    surface = TikTokColors.Surface,
    onSurface = TikTokColors.TextPrimary,
    surfaceVariant = TikTokColors.InputField,
    onSurfaceVariant = TikTokColors.TextTertiary,
    surfaceContainerLowest = TikTokColors.Canvas,
    surfaceContainerLow = TikTokColors.Surface,
    surfaceContainer = TikTokColors.Surface,
    surfaceContainerHigh = TikTokColors.InputField,
    surfaceContainerHighest = TikTokColors.InputField,
    outline = TikTokColors.DividerSubtle,
    outlineVariant = TikTokColors.DividerSubtle,
    error = TikTokColors.Rose,
    onError = TikTokColors.TextPrimary,
)

object ReelzySpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

private val TikTokShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun TikTokTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TikTokScheme,
        typography = TikTokTypography,
        shapes = TikTokShapes,
        content = content,
    )
}
