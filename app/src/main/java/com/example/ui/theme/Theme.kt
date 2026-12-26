package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorTokenHighestDark = androidx.compose.ui.graphics.Color(0xFF282834)

private val DekhloDarkColorScheme = darkColorScheme(
    primary = DekhloRed,
    onPrimary = PureWhite,
    primaryContainer = DekhloRedContainer,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = SoftWhite,
    tertiary = DekhloRedBright,
    onTertiary = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = ObsidianSurface,
    onSurface = PureWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianCard,
    surfaceContainerHighest = ColorTokenHighestDark,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder.copy(alpha = 0.6f),
)

private val DekhloLightColorScheme = lightColorScheme(
    primary = DekhloRed,
    onPrimary = PureWhite,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFFFE5E7),
    onPrimaryContainer = DekhloRedDeep,
    secondary = LightTextPrimary,
    onSecondary = PureWhite,
    secondaryContainer = LightElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = DekhloRedBright,
    onTertiary = PureWhite,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder.copy(alpha = 0.7f),
)

val DekhloShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DekhloTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DekhloDarkColorScheme else DekhloLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DekhloTypography,
        shapes = DekhloShapes,
        content = content,
    )
}
