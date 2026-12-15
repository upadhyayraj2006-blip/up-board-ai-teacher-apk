package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = IndigoInk,
    onPrimary = Color.White,
    primaryContainer = IndigoInkContainer,
    onPrimaryContainer = OnIndigoInkContainer,
    secondary = SaffronAmber,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = EmeraldSlate,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WarmIvoryBackground,
    onBackground = SlateInkText,
    surface = CrispPaperSurface,
    onSurface = SlateInkText,
    surfaceVariant = SoftParchmentVariant,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleOutlineLight,
    error = ErrorRedLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFAEC6FF),
    onPrimary = Color(0xFF0A1D4A),
    primaryContainer = IndigoInkLight,
    onPrimaryContainer = Color(0xFFE0E8FF),
    secondary = SaffronAmberLight,
    onSecondary = Color(0xFF472100),
    secondaryContainer = Color(0xFF6B3404),
    onSecondaryContainer = Color(0xFFFFE5CE),
    tertiary = EmeraldSlateLight,
    onTertiary = Color(0xFF00382C),
    tertiaryContainer = Color(0xFF0A5243),
    onTertiaryContainer = Color(0xFFC9F3E9),
    background = ObsidianBackground,
    onBackground = LuminousIvoryText,
    surface = NavySurface,
    onSurface = LuminousIvoryText,
    surfaceVariant = ElevatedNavyVariant,
    onSurfaceVariant = MutedIvoryText,
    outline = SubtleOutlineDark,
    error = ErrorRedDark,
    onError = Color(0xFF690005),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFDAD6),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Composable
fun UpBoardAiTeacherTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
