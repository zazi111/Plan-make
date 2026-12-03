package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BackgroundThemeMode(val label: String) {
    DARK_GRAY("Dark Gray"),
    WHITE("White"),
    GRAY("Gray"),
    BLACK("Black");

    fun next(): BackgroundThemeMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

// Default: Dark Gray background (#1F2937) with crisp light text and dark surfaces
private val DarkGrayColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = BlackDeep,
    primaryContainer = Gray600,
    onPrimaryContainer = PureWhite,
    secondary = Gray400,
    onSecondary = BlackDeep,
    secondaryContainer = BlackInk,
    onSecondaryContainer = SurfaceSubtle,
    tertiary = Gray200,
    onTertiary = BlackDeep,
    background = Gray800,         // #1F2937 Dark Gray
    onBackground = PureWhite,     // #FFFFFF high-readability text
    surface = Color(0xFF151C24),  // Slightly deeper dark slate gray for card separation
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF283342),
    onSurfaceVariant = Gray200,   // #E5E7EB readable secondary text
    outline = Gray600,            // #4B5563 clean border
    outlineVariant = Gray400,
    error = PureWhite,
    onError = BlackDeep
)

private val WhiteColorScheme = lightColorScheme(
    primary = BlackDeep,
    onPrimary = PureWhite,
    primaryContainer = Gray800,
    onPrimaryContainer = PureWhite,
    secondary = Gray600,
    onSecondary = PureWhite,
    secondaryContainer = Gray200,
    onSecondaryContainer = BlackInk,
    tertiary = Gray400,
    onTertiary = BlackDeep,
    background = PureWhite,       // #FFFFFF White
    onBackground = BlackInk,
    surface = SurfaceSubtle,      // #F9FAFB subtle surface
    onSurface = BlackInk,
    surfaceVariant = Gray200,
    onSurfaceVariant = Gray600,
    outline = Gray200,
    outlineVariant = Gray400,
    error = BlackDeep,
    onError = PureWhite
)

private val GrayColorScheme = lightColorScheme(
    primary = BlackDeep,
    onPrimary = PureWhite,
    primaryContainer = Gray800,
    onPrimaryContainer = PureWhite,
    secondary = Gray800,
    onSecondary = PureWhite,
    secondaryContainer = Gray400,
    onSecondaryContainer = BlackDeep,
    tertiary = Gray600,
    onTertiary = PureWhite,
    background = Gray400,         // #9CA3AF Mid Gray
    onBackground = BlackDeep,     // #0A0A0A crisp high-contrast ink
    surface = Gray200,            // #E5E7EB light gray cards
    onSurface = BlackDeep,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = Gray800,   // #1F2937 readable secondary text on gray
    outline = Gray600,
    outlineVariant = Gray800,
    error = BlackDeep,
    onError = PureWhite
)

private val BlackColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = BlackDeep,
    primaryContainer = Gray800,
    onPrimaryContainer = PureWhite,
    secondary = Gray400,
    onSecondary = BlackDeep,
    secondaryContainer = Gray800,
    onSecondaryContainer = PureWhite,
    tertiary = Gray200,
    onTertiary = BlackDeep,
    background = BlackDeep,       // #0A0A0A Black
    onBackground = PureWhite,
    surface = BlackInk,           // #111111 card surface
    onSurface = PureWhite,
    surfaceVariant = Gray800,
    onSurfaceVariant = Gray200,
    outline = Gray800,
    outlineVariant = Gray600,
    error = PureWhite,
    onError = BlackDeep
)

val StrategyShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun StrategyHubTheme(
    themeMode: BackgroundThemeMode = BackgroundThemeMode.DARK_GRAY,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        BackgroundThemeMode.DARK_GRAY -> DarkGrayColorScheme
        BackgroundThemeMode.WHITE -> WhiteColorScheme
        BackgroundThemeMode.GRAY -> GrayColorScheme
        BackgroundThemeMode.BLACK -> BlackColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StrategyTypography,
        shapes = StrategyShapes,
        content = content
    )
}
