package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.util.LogoColorExtractor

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

data class KazitaBrandTokens(
    val primary: Color = EmeraldDeep,
    val onPrimary: Color = Color.White,
    val accent: Color = CoralVibrant,
    val onAccent: Color = Color.White,
    val secondary: Color = SteelSlate,
    val background: Color = StoneBackground,
    val surface: Color = CardWhite
)

val LocalFontScaleLevel = staticCompositionLocalOf { FontScaleLevel.NORMAL }
val LocalIsLargeFontMode = staticCompositionLocalOf { false }
val LocalKazitaBrand = staticCompositionLocalOf { KazitaBrandTokens() }

@Composable
fun KazitaTheme(
    primaryColorHex: Long = 0xFF064E3B,
    accentColorHex: Long = 0xFFF97316,
    fontScaleLevel: FontScaleLevel = FontScaleLevel.NORMAL,
    content: @Composable () -> Unit
) {
    val primary = Color(primaryColorHex)
    val accent = Color(accentColorHex)
    val brandTokens = KazitaBrandTokens(
        primary = primary,
        onPrimary = LogoColorExtractor.contrastingContentColor(primary),
        accent = accent,
        onAccent = LogoColorExtractor.contrastingContentColor(accent),
        secondary = SteelSlate,
        background = StoneBackground,
        surface = CardWhite
    )

    val colorScheme = lightColorScheme(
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
        surfaceVariant = Color(0xFFF3F4F6),
        onSurfaceVariant = TextSecondaryDark,
        outline = CardBorder
    )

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
