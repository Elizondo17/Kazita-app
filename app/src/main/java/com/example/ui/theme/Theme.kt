package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.util.LogoColorExtractor

enum class ThemeMode(val label: String) {
    LIGHT("Modo Claro"),
    DARK("Modo Oscuro"),
    SYSTEM("Sistema")
}

enum class FontScaleLevel(
    val label: String,
    val scaleFactor: Float,
    val description: String
) {
    NORMAL("Normal", 1.0f, "100% • Tamaño estándar"),
    GRANDE("Grande", 1.18f, "118% • Lectura cómoda"),
    CHICATO("Modo Chicato", 1.35f, "135% • Letra grande en mostrador"),
    ULTRA_GRANDE("Máximo", 1.50f, "150% • Visibilidad máxima")
}

enum class KazitaWindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

data class KazitaBrandTokens(
    val isDark: Boolean = false,
    val primary: Color = EmeraldDeep,
    val onPrimary: Color = Color.White,
    val primaryContent: Color = EmeraldDeep,
    val accent: Color = CoralVibrant,
    val onAccent: Color = Color.White,
    val secondary: Color = SteelSlate,
    val secondaryContent: Color = SteelSlate,
    val background: Color = StoneBackground,
    val surface: Color = CardWhite,
    val surfaceVariant: Color = SurfaceSoftLight,
    val border: Color = CardBorder,
    val textPrimary: Color = TextDark,
    val textSecondary: Color = TextSecondaryDark,
    val textMuted: Color = TextMutedLight,
    val positiveGreen: Color = StockGreen,
    val warningAmber: Color = StockAmberTextLight,
    val errorRed: Color = StockRed
)

val LocalFontScaleLevel = staticCompositionLocalOf { FontScaleLevel.NORMAL }
val LocalIsLargeFontMode = staticCompositionLocalOf { false }
val LocalKazitaBrand = staticCompositionLocalOf { KazitaBrandTokens() }
val LocalKazitaWindowWidthClass = staticCompositionLocalOf { KazitaWindowWidthClass.COMPACT }

@Composable
fun resolveIsDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun KazitaTheme(
    primaryColorHex: Long = 0xFF064E3B,
    accentColorHex: Long = 0xFFF97316,
    themeMode: ThemeMode = ThemeMode.LIGHT,
    fontScaleLevel: FontScaleLevel = FontScaleLevel.NORMAL,
    content: @Composable () -> Unit
) {
    val isDark = resolveIsDarkTheme(themeMode)
    val primary = Color(primaryColorHex)
    val accent = Color(accentColorHex)

    // Ensure primary-colored text/icons on dark cards maintain crisp contrast
    val darkReadablePrimary = lerp(primary, Color(0xFF6EE7B7), 0.55f)

    val brandTokens = if (isDark) {
        KazitaBrandTokens(
            isDark = true,
            primary = primary,
            onPrimary = LogoColorExtractor.contrastingContentColor(primary),
            primaryContent = darkReadablePrimary,
            accent = accent,
            onAccent = LogoColorExtractor.contrastingContentColor(accent),
            secondary = SteelSlate,
            secondaryContent = TextLightSecondary,
            background = DarkBackground,
            surface = DarkSurface,
            surfaceVariant = DarkSurfaceVariant,
            border = DarkBorder,
            textPrimary = TextLightPrimary,
            textSecondary = TextLightSecondary,
            textMuted = TextLightMuted,
            positiveGreen = StockGreenDark,
            warningAmber = StockAmberTextDark,
            errorRed = StockRedDark
        )
    } else {
        KazitaBrandTokens(
            isDark = false,
            primary = primary,
            onPrimary = LogoColorExtractor.contrastingContentColor(primary),
            primaryContent = primary,
            accent = accent,
            onAccent = LogoColorExtractor.contrastingContentColor(accent),
            secondary = SteelSlate,
            secondaryContent = SteelSlate,
            background = StoneBackground,
            surface = CardWhite,
            surfaceVariant = SurfaceSoftLight,
            border = CardBorder,
            textPrimary = TextDark,
            textSecondary = TextSecondaryDark,
            textMuted = TextMutedLight,
            positiveGreen = StockGreen,
            warningAmber = StockAmberTextLight,
            errorRed = StockRed
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = brandTokens.primaryContent,
            onPrimary = Color(0xFF052E23),
            primaryContainer = brandTokens.primary.copy(alpha = 0.35f),
            onPrimaryContainer = TextLightPrimary,
            secondary = brandTokens.secondaryContent,
            onSecondary = DarkBackground,
            tertiary = brandTokens.accent,
            onTertiary = brandTokens.onAccent,
            tertiaryContainer = brandTokens.accent.copy(alpha = 0.22f),
            onTertiaryContainer = TextLightPrimary,
            error = StockRedDark,
            onError = DarkBackground,
            background = DarkBackground,
            onBackground = TextLightPrimary,
            surface = DarkSurface,
            onSurface = TextLightPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = TextLightSecondary,
            outline = DarkBorder
        )
    } else {
        lightColorScheme(
            primary = brandTokens.primary,
            onPrimary = brandTokens.onPrimary,
            primaryContainer = brandTokens.primary.copy(alpha = 0.14f),
            onPrimaryContainer = brandTokens.primary,
            secondary = brandTokens.secondary,
            onSecondary = Color.White,
            tertiary = brandTokens.accent,
            onTertiary = brandTokens.onAccent,
            tertiaryContainer = brandTokens.accent.copy(alpha = 0.16f),
            onTertiaryContainer = TextDark,
            error = StockRed,
            onError = Color.White,
            background = StoneBackground,
            onBackground = TextDark,
            surface = CardWhite,
            onSurface = TextDark,
            surfaceVariant = SurfaceSoftLight,
            onSurfaceVariant = TextSecondaryDark,
            outline = CardBorder
        )
    }

    val currentDensity = LocalDensity.current
    val targetFontScale = currentDensity.fontScale * fontScaleLevel.scaleFactor
    val isLargeMode = fontScaleLevel.scaleFactor >= 1.30f || targetFontScale >= 1.30f

    CompositionLocalProvider(
        LocalDensity provides Density(
            density = currentDensity.density,
            fontScale = targetFontScale
        ),
        LocalFontScaleLevel provides fontScaleLevel,
        LocalIsLargeFontMode provides isLargeMode,
        LocalKazitaBrand provides brandTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
