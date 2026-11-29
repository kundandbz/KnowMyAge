package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val safe: Color,
    val safeContainer: Color,
    val onSafeContainer: Color,
    val caution: Color,
    val cautionContainer: Color,
    val onCautionContainer: Color,
    val alert: Color,
    val alertContainer: Color,
    val onAlertContainer: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val heroOnSurface: Color,
    val heroAccent: Color,
    val heroBorder: Color,
    val cardBorder: Color,
    val isDark: Boolean
)

private val LightSemanticColors = SemanticColors(
    safe = SafeEmerald,
    safeContainer = SafeContainerLight,
    onSafeContainer = Color(0xFF065F46),
    caution = CautionAmber,
    cautionContainer = CautionContainerLight,
    onCautionContainer = Color(0xFF92400E),
    alert = AlertRose,
    alertContainer = AlertContainerLight,
    onAlertContainer = Color(0xFF991B1B),
    heroStart = NavyDeep,
    heroMid = NavyHeroMid,
    heroEnd = Color(0xFF172C66),
    heroOnSurface = Color(0xFFF8FAFC),
    heroAccent = TealBright,
    heroBorder = Color(0xFF2B4A8A),
    cardBorder = BorderLight,
    isDark = false
)

private val DarkSemanticColors = SemanticColors(
    safe = SafeEmeraldBright,
    safeContainer = SafeContainerDark,
    onSafeContainer = Color(0xFFA7F3D0),
    caution = CautionAmberBright,
    cautionContainer = CautionContainerDark,
    onCautionContainer = Color(0xFFFDE68A),
    alert = AlertRoseBright,
    alertContainer = AlertContainerDark,
    onAlertContainer = Color(0xFFFECACA),
    heroStart = Color(0xFF0B1429),
    heroMid = Color(0xFF122347),
    heroEnd = Color(0xFF182D5B),
    heroOnSurface = Color(0xFFF8FAFC),
    heroAccent = TealBright,
    heroBorder = Color(0xFF2E4B85),
    cardBorder = BorderDark,
    isDark = true
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val KnowMyAgeLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = IndigoAccent,
    onTertiary = Color.White,
    tertiaryContainer = IndigoContainerLight,
    onTertiaryContainer = Color(0xFF312E81),
    background = AlabasterCanvas,
    onBackground = NavyDeep,
    surface = SurfaceWhite,
    onSurface = NavyDeep,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SlateMuted,
    outline = BorderLight,
    outlineVariant = Color(0xFFCBD5E1),
    error = AlertRose,
    onError = Color.White,
    errorContainer = AlertContainerLight,
    onErrorContainer = Color(0xFF991B1B)
)

private val KnowMyAgeDarkColorScheme = darkColorScheme(
    primary = CobaltBright,
    onPrimary = Color(0xFF0A1224),
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = TealBright,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = IndigoBright,
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = IndigoContainerDark,
    onTertiaryContainer = Color(0xFFE0E7FF),
    background = ObsidianCanvas,
    onBackground = Color(0xFFF1F5F9),
    surface = NavyElevated,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = SlateSubtle,
    outline = BorderDark,
    outlineVariant = Color(0xFF334155),
    error = AlertRoseBright,
    onError = Color(0xFF450A0A),
    errorContainer = AlertContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val KnowMyAgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

@Composable
fun KnowMyAgeTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) KnowMyAgeDarkColorScheme else KnowMyAgeLightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KnowMyAgeTypography,
            shapes = KnowMyAgeShapes,
            content = content
        )
    }
}
