package com.example.data.model

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Logo y marca de agua por tienda (stores/{storeId}/settings/branding)
// ---------------------------------------------------------------------------

const val MAX_BRANDING_PHRASE_CHARS = 40
const val MIN_BRANDING_LOGO_PX = 512
const val MAX_BRANDING_UPSCALE_FACTOR = 1.5f
const val MIN_LEGIBLE_WATERMARK_PX_AT_1080 = 48f
const val DEFAULT_WHITE_BG_THRESHOLD = 245
const val PUBLIC_LOGO_MAX_PX = 256
const val PUBLIC_LOGO_MAX_BYTES = 30_000
const val PUBLIC_LOGO_MAX_DATA_URI_CHARS = 42_000
const val PUBLIC_CATALOG_SAFE_MAX_BYTES = 900_000
const val DEFAULT_CENTER_SEAL_SIZE_PERCENT = 22f

const val BRANDING_SIZE_MIN_PERCENT = 5f
const val BRANDING_SIZE_MAX_PERCENT = 40f
const val BRANDING_OPACITY_MIN_PERCENT = 20f
const val BRANDING_OPACITY_MAX_PERCENT = 100f

enum class BrandingMode(val label: String) {
    LOGO("Logo"),
    STORE_NAME("Nombre de la tienda"),
    CUSTOM_PHRASE("Frase propia"),
    LOGO_AND_NAME("Logo y nombre"),
    NONE("Ninguna");

    companion object {
        fun fromRaw(raw: String?): BrandingMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LOGO
    }
}

enum class LogoColorVariant(val label: String) {
    ORIGINAL("Tal cual"),
    WHITE("Blanco"),
    BLACK("Negro"),
    AUTO("Automático");

    companion object {
        fun fromRaw(raw: String?): LogoColorVariant =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: AUTO
    }
}

enum class LogoShape(val label: String) {
    NONE("Sin forma"),
    CIRCLE("Círculo"),
    ROUNDED_SQUARE("Cuadrado redondeado"),
    HEXAGON("Hexágono"),
    HANG_TAG("Etiqueta colgante");

    companion object {
        fun fromRaw(raw: String?): LogoShape =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class LogoBackground(val label: String) {
    TRANSPARENT("Transparente"),
    WHITE("Blanco"),
    BLACK("Negro"),
    STORE_COLOR("Color de la tienda"),
    GLASS("Vidrio");

    companion object {
        fun fromRaw(raw: String?): LogoBackground =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TRANSPARENT
    }
}

enum class LogoBorderColorMode(val label: String) {
    NONE("Sin borde"),
    STORE_PRIMARY("Color principal"),
    STORE_ACCENT("Color de acento"),
    WHITE("Blanco"),
    BLACK("Negro");

    companion object {
        fun fromRaw(raw: String?): LogoBorderColorMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class WatermarkScope(val label: String) {
    PER_PHOTO("En cada foto"),
    CENTER_SEAL("Sello central"),
    BOTH("Ambas");

    companion object {
        fun fromRaw(raw: String?): WatermarkScope =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PER_PHOTO
    }
}

enum class BrandingPreset(val label: String) {
    DISCREET("Discreto"),
    ROUND_SEAL("Sello redondo"),
    HANG_TAG("Etiqueta colgante"),
    BORDERED_BADGE("Insignia con borde"),
    STRONG("Fuerte"),
    CUSTOM("Personalizado");

    companion object {
        fun fromRaw(raw: String?): BrandingPreset =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DISCREET
    }
}

enum class BrandingAnchor9(val label: String, val xPercent: Float, val yPercent: Float) {
    TOP_LEFT("Arriba izq.", 8f, 8f),
    TOP_CENTER("Arriba centro", 50f, 8f),
    TOP_RIGHT("Arriba der.", 92f, 8f),
    CENTER_LEFT("Centro izq.", 8f, 50f),
    CENTER("Centro", 50f, 50f),
    CENTER_RIGHT("Centro der.", 92f, 50f),
    BOTTOM_LEFT("Abajo izq.", 8f, 92f),
    BOTTOM_CENTER("Abajo centro", 50f, 92f),
    BOTTOM_RIGHT("Abajo der.", 92f, 92f)
}

data class BrandingPlacementRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f

    fun intersects(other: BrandingPlacementRect): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top
}

data class ResolvedWatermarkPlacement(
    val rect: BrandingPlacementRect,
    val wasDisplaced: Boolean,
    val displacementReason: String = ""
)

data class SnapGuideResult(
    val xPercent: Float,
    val yPercent: Float,
    val snappedVerticalGuide: Float? = null,
    val snappedHorizontalGuide: Float? = null
)

data class LogoSizeQualityReport(
    val widthPx: Int,
    val heightPx: Int,
    val isTooSmall: Boolean,
    val warningMessage: String? = null
)

data class StoreBrandingConfig(
    val storeId: String = "",
    val modeRaw: String = BrandingMode.LOGO.name,
    val customPhrase: String = "",
    val headerLogoUri: String = "",
    val watermarkLogoUri: String = "",
    val fillerLogoUri: String = "",
    val colorVariantRaw: String = LogoColorVariant.AUTO.name,
    val autoCropMargins: Boolean = true,
    val removeWhiteBg: Boolean = false,
    val whiteBgThreshold: Int = DEFAULT_WHITE_BG_THRESHOLD,
    val shapeRaw: String = LogoShape.NONE.name,
    val backgroundRaw: String = LogoBackground.TRANSPARENT.name,
    val borderColorModeRaw: String = LogoBorderColorMode.NONE.name,
    val borderWidthPx: Float = 0f,
    val softShadow: Boolean = true,
    val innerPaddingPercent: Float = 8f,
    val applyShapeToHeader: Boolean = true,
    val posXPercent: Float = 92f,
    val posYPercent: Float = 8f,
    val sizePercent: Float = 12f,
    val opacityPercent: Float = 60f,
    val scopeRaw: String = WatermarkScope.PER_PHOTO.name,
    val centerSealSizePercent: Float = DEFAULT_CENTER_SEAL_SIZE_PERCENT,
    val centerSealXPercent: Float = 50f,
    val centerSealYPercent: Float = 50f,
    val fillEmptyWithBrand: Boolean = true,
    val presetRaw: String = BrandingPreset.DISCREET.name,
    val applyToSocialPosts: Boolean = true,
    val applyToPdfCatalog: Boolean = true,
    val applyToWebCatalog: Boolean = true,
    val updatedAtMs: Long = 0L
) {
    val mode: BrandingMode get() = BrandingMode.fromRaw(modeRaw)
    val colorVariant: LogoColorVariant get() = LogoColorVariant.fromRaw(colorVariantRaw)
    val shape: LogoShape get() = LogoShape.fromRaw(shapeRaw)
    val background: LogoBackground get() = LogoBackground.fromRaw(backgroundRaw)
    val borderColorMode: LogoBorderColorMode get() = LogoBorderColorMode.fromRaw(borderColorModeRaw)
    val scope: WatermarkScope get() = WatermarkScope.fromRaw(scopeRaw)
    val preset: BrandingPreset get() = BrandingPreset.fromRaw(presetRaw)

    fun normalized(): StoreBrandingConfig = copy(
        customPhrase = customPhrase.trim().take(MAX_BRANDING_PHRASE_CHARS),
        whiteBgThreshold = whiteBgThreshold.coerceIn(200, 255),
        borderWidthPx = borderWidthPx.coerceIn(0f, 6f),
        innerPaddingPercent = innerPaddingPercent.coerceIn(0f, 25f),
        posXPercent = posXPercent.coerceIn(0f, 100f),
        posYPercent = posYPercent.coerceIn(0f, 100f),
        sizePercent = sizePercent.coerceIn(BRANDING_SIZE_MIN_PERCENT, BRANDING_SIZE_MAX_PERCENT),
        opacityPercent = opacityPercent.coerceIn(BRANDING_OPACITY_MIN_PERCENT, BRANDING_OPACITY_MAX_PERCENT),
        centerSealSizePercent = centerSealSizePercent.coerceIn(BRANDING_SIZE_MIN_PERCENT, BRANDING_SIZE_MAX_PERCENT),
        centerSealXPercent = centerSealXPercent.coerceIn(0f, 100f),
        centerSealYPercent = centerSealYPercent.coerceIn(0f, 100f)
    )

    fun resolveHeaderLogoUri(fallbackStoreLogo: String): String =
        headerLogoUri.trim().ifBlank { fallbackStoreLogo.trim() }

    fun resolveWatermarkLogoUri(fallbackStoreLogo: String): String =
        watermarkLogoUri.trim().ifBlank { fallbackStoreLogo.trim() }

    fun resolveFillerLogoUri(fallbackStoreLogo: String): String =
        fillerLogoUri.trim().ifBlank { fallbackStoreLogo.trim() }

    fun isPerPhotoActive(): Boolean =
        mode != BrandingMode.NONE && (scope == WatermarkScope.PER_PHOTO || scope == WatermarkScope.BOTH)

    fun isCenterSealActive(): Boolean =
        mode != BrandingMode.NONE && (scope == WatermarkScope.CENTER_SEAL || scope == WatermarkScope.BOTH)

    fun markCustom(): StoreBrandingConfig = copy(presetRaw = BrandingPreset.CUSTOM.name)

    fun estimatedWidthPxAt1080(cols: Int = 1): Float {
        val cellWidthAt1080 = 1080f / cols.coerceAtLeast(1)
        return cellWidthAt1080 * (sizePercent.coerceIn(BRANDING_SIZE_MIN_PERCENT, BRANDING_SIZE_MAX_PERCENT) / 100f)
    }

    fun isBelowMinLegibleSize(cols: Int = 1): Boolean =
        mode != BrandingMode.NONE && estimatedWidthPxAt1080(cols) < MIN_LEGIBLE_WATERMARK_PX_AT_1080

    fun toWebWatermarkMap(): Map<String, Any> {
        val clean = normalized()
        return linkedMapOf(
            "enabled" to (clean.applyToWebCatalog && clean.mode != BrandingMode.NONE),
            "mode" to clean.mode.name,
            "phrase" to clean.customPhrase,
            "colorVariant" to clean.colorVariant.name,
            "shape" to clean.shape.name,
            "background" to clean.background.name,
            "borderColorMode" to clean.borderColorMode.name,
            "borderWidthPx" to clean.borderWidthPx.toDouble(),
            "softShadow" to clean.softShadow,
            "innerPaddingPercent" to clean.innerPaddingPercent.toDouble(),
            "posX" to clean.posXPercent.toDouble(),
            "posY" to clean.posYPercent.toDouble(),
            "size" to clean.sizePercent.toDouble(),
            "opacity" to clean.opacityPercent.toDouble(),
            "preset" to clean.preset.name
        )
    }

    fun toFirestoreMap(storeIdOverride: String = storeId): Map<String, Any> {
        val clean = normalized()
        return linkedMapOf(
            "storeId" to storeIdOverride,
            "modeRaw" to clean.mode.name,
            "customPhrase" to clean.customPhrase,
            "headerLogoUri" to clean.headerLogoUri.trim().take(400),
            "watermarkLogoUri" to clean.watermarkLogoUri.trim().take(400),
            "fillerLogoUri" to clean.fillerLogoUri.trim().take(400),
            "colorVariantRaw" to clean.colorVariant.name,
            "autoCropMargins" to clean.autoCropMargins,
            "removeWhiteBg" to clean.removeWhiteBg,
            "whiteBgThreshold" to clean.whiteBgThreshold,
            "shapeRaw" to clean.shape.name,
            "backgroundRaw" to clean.background.name,
            "borderColorModeRaw" to clean.borderColorMode.name,
            "borderWidthPx" to clean.borderWidthPx.toDouble(),
            "softShadow" to clean.softShadow,
            "innerPaddingPercent" to clean.innerPaddingPercent.toDouble(),
            "applyShapeToHeader" to clean.applyShapeToHeader,
            "posXPercent" to clean.posXPercent.toDouble(),
            "posYPercent" to clean.posYPercent.toDouble(),
            "sizePercent" to clean.sizePercent.toDouble(),
            "opacityPercent" to clean.opacityPercent.toDouble(),
            "scopeRaw" to clean.scope.name,
            "centerSealSizePercent" to clean.centerSealSizePercent.toDouble(),
            "centerSealXPercent" to clean.centerSealXPercent.toDouble(),
            "centerSealYPercent" to clean.centerSealYPercent.toDouble(),
            "fillEmptyWithBrand" to clean.fillEmptyWithBrand,
            "presetRaw" to clean.preset.name,
            "applyToSocialPosts" to clean.applyToSocialPosts,
            "applyToPdfCatalog" to clean.applyToPdfCatalog,
            "applyToWebCatalog" to clean.applyToWebCatalog,
            "updatedAtMs" to clean.updatedAtMs.coerceAtLeast(0L)
        )
    }

    companion object {
        fun applyPreset(base: StoreBrandingConfig, preset: BrandingPreset): StoreBrandingConfig {
            val clean = base.normalized()
            return when (preset) {
                BrandingPreset.DISCREET -> clean.copy(
                    presetRaw = BrandingPreset.DISCREET.name,
                    shapeRaw = LogoShape.NONE.name,
                    backgroundRaw = LogoBackground.TRANSPARENT.name,
                    borderColorModeRaw = LogoBorderColorMode.NONE.name,
                    borderWidthPx = 0f,
                    softShadow = true,
                    innerPaddingPercent = 4f,
                    colorVariantRaw = LogoColorVariant.AUTO.name,
                    sizePercent = 12f,
                    posXPercent = BrandingAnchor9.TOP_RIGHT.xPercent,
                    posYPercent = BrandingAnchor9.TOP_RIGHT.yPercent,
                    opacityPercent = 60f,
                    scopeRaw = WatermarkScope.PER_PHOTO.name
                )
                BrandingPreset.ROUND_SEAL -> clean.copy(
                    presetRaw = BrandingPreset.ROUND_SEAL.name,
                    shapeRaw = LogoShape.CIRCLE.name,
                    backgroundRaw = LogoBackground.WHITE.name,
                    borderColorModeRaw = LogoBorderColorMode.STORE_PRIMARY.name,
                    borderWidthPx = 2f,
                    softShadow = true,
                    innerPaddingPercent = 12f,
                    colorVariantRaw = LogoColorVariant.ORIGINAL.name,
                    sizePercent = 16f,
                    posXPercent = BrandingAnchor9.TOP_RIGHT.xPercent,
                    posYPercent = BrandingAnchor9.TOP_RIGHT.yPercent,
                    opacityPercent = 90f,
                    scopeRaw = WatermarkScope.PER_PHOTO.name
                )
                BrandingPreset.HANG_TAG -> clean.copy(
                    presetRaw = BrandingPreset.HANG_TAG.name,
                    shapeRaw = LogoShape.HANG_TAG.name,
                    backgroundRaw = LogoBackground.STORE_COLOR.name,
                    borderColorModeRaw = LogoBorderColorMode.STORE_ACCENT.name,
                    borderWidthPx = 1.5f,
                    softShadow = true,
                    innerPaddingPercent = 12f,
                    colorVariantRaw = LogoColorVariant.AUTO.name,
                    sizePercent = 18f,
                    posXPercent = BrandingAnchor9.TOP_RIGHT.xPercent,
                    posYPercent = BrandingAnchor9.TOP_RIGHT.yPercent,
                    opacityPercent = 95f,
                    scopeRaw = WatermarkScope.PER_PHOTO.name
                )
                BrandingPreset.BORDERED_BADGE -> clean.copy(
                    presetRaw = BrandingPreset.BORDERED_BADGE.name,
                    shapeRaw = LogoShape.ROUNDED_SQUARE.name,
                    backgroundRaw = LogoBackground.GLASS.name,
                    borderColorModeRaw = LogoBorderColorMode.STORE_PRIMARY.name,
                    borderWidthPx = 2f,
                    softShadow = true,
                    innerPaddingPercent = 10f,
                    colorVariantRaw = LogoColorVariant.AUTO.name,
                    sizePercent = 16f,
                    posXPercent = BrandingAnchor9.BOTTOM_LEFT.xPercent,
                    posYPercent = BrandingAnchor9.BOTTOM_LEFT.yPercent,
                    opacityPercent = 90f,
                    scopeRaw = WatermarkScope.PER_PHOTO.name
                )
                BrandingPreset.STRONG -> clean.copy(
                    presetRaw = BrandingPreset.STRONG.name,
                    shapeRaw = LogoShape.NONE.name,
                    backgroundRaw = LogoBackground.TRANSPARENT.name,
                    borderColorModeRaw = LogoBorderColorMode.NONE.name,
                    borderWidthPx = 0f,
                    softShadow = false,
                    innerPaddingPercent = 0f,
                    colorVariantRaw = LogoColorVariant.AUTO.name,
                    sizePercent = 28f,
                    posXPercent = BrandingAnchor9.CENTER.xPercent,
                    posYPercent = BrandingAnchor9.CENTER.yPercent,
                    opacityPercent = 35f,
                    scopeRaw = WatermarkScope.BOTH.name,
                    centerSealSizePercent = DEFAULT_CENTER_SEAL_SIZE_PERCENT,
                    centerSealXPercent = 50f,
                    centerSealYPercent = 50f
                )
                BrandingPreset.CUSTOM -> clean.copy(presetRaw = BrandingPreset.CUSTOM.name)
            }
        }

        /**
         * Migra los valores anteriores de `SocialPostPreferences` sin romper nada.
         * No toca `diagonalWatermark`.
         */
        fun migrateFromLegacySocialPrefs(
            storeId: String,
            legacy: SocialPostPreferences,
            hasCustomStoreLogo: Boolean = true
        ): StoreBrandingConfig {
            val base = applyPreset(StoreBrandingConfig(storeId = storeId), BrandingPreset.DISCREET)
            val mappedSize = when (legacy.watermarkSize()) {
                SocialWatermarkSize.SMALL -> 14f
                SocialWatermarkSize.MEDIUM -> 20f
            }
            val mappedOpacity = (legacy.clampedWatermarkOpacity() * 100f)
                .coerceIn(BRANDING_OPACITY_MIN_PERCENT, BRANDING_OPACITY_MAX_PERCENT)
            val mappedMode = when {
                !legacy.watermarkEnabled -> BrandingMode.NONE
                hasCustomStoreLogo -> BrandingMode.LOGO
                else -> BrandingMode.STORE_NAME
            }
            return base.copy(
                modeRaw = mappedMode.name,
                sizePercent = mappedSize,
                opacityPercent = mappedOpacity,
                fillEmptyWithBrand = legacy.fillEmptyWithBrand,
                presetRaw = if (legacy.watermarkEnabled) BrandingPreset.CUSTOM.name else BrandingPreset.DISCREET.name
            ).normalized()
        }

        fun fromFirestoreMap(storeId: String, map: Map<String, Any?>?): StoreBrandingConfig? {
            if (map == null || map.isEmpty()) return null
            return StoreBrandingConfig(
                storeId = (map["storeId"] as? String)?.trim().orEmpty().ifBlank { storeId },
                modeRaw = (map["modeRaw"] as? String) ?: BrandingMode.LOGO.name,
                customPhrase = (map["customPhrase"] as? String).orEmpty(),
                headerLogoUri = (map["headerLogoUri"] as? String).orEmpty(),
                watermarkLogoUri = (map["watermarkLogoUri"] as? String).orEmpty(),
                fillerLogoUri = (map["fillerLogoUri"] as? String).orEmpty(),
                colorVariantRaw = (map["colorVariantRaw"] as? String) ?: LogoColorVariant.AUTO.name,
                autoCropMargins = map["autoCropMargins"] as? Boolean ?: true,
                removeWhiteBg = map["removeWhiteBg"] as? Boolean ?: false,
                whiteBgThreshold = (map["whiteBgThreshold"] as? Number)?.toInt() ?: DEFAULT_WHITE_BG_THRESHOLD,
                shapeRaw = (map["shapeRaw"] as? String) ?: LogoShape.NONE.name,
                backgroundRaw = (map["backgroundRaw"] as? String) ?: LogoBackground.TRANSPARENT.name,
                borderColorModeRaw = (map["borderColorModeRaw"] as? String) ?: LogoBorderColorMode.NONE.name,
                borderWidthPx = (map["borderWidthPx"] as? Number)?.toFloat() ?: 0f,
                softShadow = map["softShadow"] as? Boolean ?: true,
                innerPaddingPercent = (map["innerPaddingPercent"] as? Number)?.toFloat() ?: 8f,
                applyShapeToHeader = map["applyShapeToHeader"] as? Boolean ?: true,
                posXPercent = (map["posXPercent"] as? Number)?.toFloat() ?: 92f,
                posYPercent = (map["posYPercent"] as? Number)?.toFloat() ?: 8f,
                sizePercent = (map["sizePercent"] as? Number)?.toFloat() ?: 12f,
                opacityPercent = (map["opacityPercent"] as? Number)?.toFloat() ?: 60f,
                scopeRaw = (map["scopeRaw"] as? String) ?: WatermarkScope.PER_PHOTO.name,
                centerSealSizePercent = (map["centerSealSizePercent"] as? Number)?.toFloat() ?: DEFAULT_CENTER_SEAL_SIZE_PERCENT,
                centerSealXPercent = (map["centerSealXPercent"] as? Number)?.toFloat() ?: 50f,
                centerSealYPercent = (map["centerSealYPercent"] as? Number)?.toFloat() ?: 50f,
                fillEmptyWithBrand = map["fillEmptyWithBrand"] as? Boolean ?: true,
                presetRaw = (map["presetRaw"] as? String) ?: BrandingPreset.DISCREET.name,
                applyToSocialPosts = map["applyToSocialPosts"] as? Boolean ?: true,
                applyToPdfCatalog = map["applyToPdfCatalog"] as? Boolean ?: true,
                applyToWebCatalog = map["applyToWebCatalog"] as? Boolean ?: true,
                updatedAtMs = (map["updatedAtMs"] as? Number)?.toLong() ?: 0L
            ).normalized()
        }
    }
}

fun validateLogoQuality(widthPx: Int, heightPx: Int): LogoSizeQualityReport {
    val safeW = widthPx.coerceAtLeast(0)
    val safeH = heightPx.coerceAtLeast(0)
    val minSide = min(safeW, safeH)
    val tooSmall = minSide in 1 until MIN_BRANDING_LOGO_PX
    return LogoSizeQualityReport(
        widthPx = safeW,
        heightPx = safeH,
        isTooSmall = tooSmall,
        warningMessage = if (tooSmall) "Tu logo es chico; subí uno de al menos 512 px." else null
    )
}

/**
 * Elige entre variante blanca o negra según la luminosidad (0..1) con histéresis
 * para evitar parpadeos entre fotos de brillo parecido.
 */
fun chooseAutoVariantWithHysteresis(
    luminance: Double,
    previousIsLightLogo: Boolean? = null,
    darkToLightThreshold: Double = 0.46,
    lightToDarkThreshold: Double = 0.58
): Boolean {
    val lum = luminance.coerceIn(0.0, 1.0)
    return when (previousIsLightLogo) {
        true -> lum <= lightToDarkThreshold
        false -> lum < darkToLightThreshold
        null -> lum < 0.52
    }
}

/**
 * Evalúa si un logo "Tal cual" necesita un contenedor automático por bajo contraste.
 */
fun needsAutoBackdropForOriginal(
    logoAvgLuminance: Double,
    zoneLuminance: Double,
    minDelta: Double = 0.24
): Boolean = abs(logoAvgLuminance.coerceIn(0.0, 1.0) - zoneLuminance.coerceIn(0.0, 1.0)) < minDelta

/**
 * Guías magnéticas (bordes 8/92, tercios 33.3/66.7, centro 50) para arrastre libre.
 */
fun snapBrandingPercent(
    rawXPercent: Float,
    rawYPercent: Float,
    threshold: Float = 3.5f
): SnapGuideResult {
    val guides = listOf(8f, 33.3f, 50f, 66.7f, 92f)
    var x = rawXPercent.coerceIn(0f, 100f)
    var y = rawYPercent.coerceIn(0f, 100f)
    var snappedV: Float? = null
    var snappedH: Float? = null
    guides.forEach { g ->
        if (snappedV == null && abs(x - g) <= threshold) {
            x = g
            snappedV = g
        }
        if (snappedH == null && abs(y - g) <= threshold) {
            y = g
            snappedH = g
        }
    }
    return SnapGuideResult(x, y, snappedV, snappedH)
}

/**
 * Convierte porcentajes (0..100) en un rectángulo dentro de cualquier celda o collage,
 * garantizando que no se salga de los márgenes seguros.
 */
fun computePlacementRectFromPercent(
    container: BrandingPlacementRect,
    posXPercent: Float,
    posYPercent: Float,
    widthPx: Float,
    heightPx: Float,
    edgePad: Float
): BrandingPlacementRect {
    val safeW = widthPx.coerceIn(1f, (container.width - edgePad * 2f).coerceAtLeast(1f))
    val safeH = heightPx.coerceIn(1f, (container.height - edgePad * 2f).coerceAtLeast(1f))
    val minCx = container.left + edgePad + safeW / 2f
    val maxCx = (container.right - edgePad - safeW / 2f).coerceAtLeast(minCx)
    val minCy = container.top + edgePad + safeH / 2f
    val maxCy = (container.bottom - edgePad - safeH / 2f).coerceAtLeast(minCy)
    val cx = minCx + (maxCx - minCx) * (posXPercent.coerceIn(0f, 100f) / 100f)
    val cy = minCy + (maxCy - minCy) * (posYPercent.coerceIn(0f, 100f) / 100f)
    return BrandingPlacementRect(
        left = cx - safeW / 2f,
        top = cy - safeH / 2f,
        right = cx + safeW / 2f,
        bottom = cy + safeH / 2f
    )
}

/**
 * Evita tapar etiquetas de precio, nombres y cintas moviendo la marca lo mínimo posible
 * dentro de la misma esquina o borde, sin ocultarla.
 */
fun resolveNonCollidingWatermarkRect(
    desired: BrandingPlacementRect,
    container: BrandingPlacementRect,
    obstacles: List<BrandingPlacementRect>,
    edgePad: Float,
    gap: Float = 6f
): ResolvedWatermarkPlacement {
    val activeObstacles = obstacles.filter { it.width > 0f && it.height > 0f }
    if (activeObstacles.none { desired.intersects(it) }) {
        return ResolvedWatermarkPlacement(rect = desired, wasDisplaced = false)
    }

    val w = desired.width
    val h = desired.height
    val candidates = mutableListOf<Pair<BrandingPlacementRect, String>>()

    fun clamped(l: Float, t: Float): BrandingPlacementRect {
        val cl = l.coerceIn(container.left + edgePad, (container.right - edgePad - w).coerceAtLeast(container.left + edgePad))
        val ct = t.coerceIn(container.top + edgePad, (container.bottom - edgePad - h).coerceAtLeast(container.top + edgePad))
        return BrandingPlacementRect(cl, ct, cl + w, ct + h)
    }

    val preferDown = desired.centerY <= container.centerY
    for (obs in activeObstacles) {
        if (desired.intersects(obs)) {
            if (preferDown) {
                candidates += clamped(desired.left, obs.bottom + gap) to "Se bajó para no tapar una etiqueta."
                candidates += clamped(obs.left - gap - w, desired.top) to "Se corrió para no tapar una etiqueta."
                candidates += clamped(obs.right + gap, desired.top) to "Se corrió para no tapar una etiqueta."
                candidates += clamped(desired.left, obs.top - gap - h) to "Se subió para no tapar una etiqueta."
            } else {
                candidates += clamped(desired.left, obs.top - gap - h) to "Se subió para no tapar una etiqueta."
                candidates += clamped(obs.left - gap - w, desired.top) to "Se corrió para no tapar una etiqueta."
                candidates += clamped(obs.right + gap, desired.top) to "Se corrió para no tapar una etiqueta."
                candidates += clamped(desired.left, obs.bottom + gap) to "Se bajó para no tapar una etiqueta."
            }
        }
    }

    val clearCandidate = candidates.firstOrNull { (cand, _) ->
        activeObstacles.none { cand.intersects(it) }
    }
    if (clearCandidate != null) {
        return ResolvedWatermarkPlacement(
            rect = clearCandidate.first,
            wasDisplaced = true,
            displacementReason = clearCandidate.second
        )
    }

    // Fallback: pick candidate with smallest total overlap area
    fun overlapArea(a: BrandingPlacementRect, b: BrandingPlacementRect): Float {
        val ox = (min(a.right, b.right) - max(a.left, b.left)).coerceAtLeast(0f)
        val oy = (min(a.bottom, b.bottom) - max(a.top, b.top)).coerceAtLeast(0f)
        return ox * oy
    }

    val best = candidates.minByOrNull { (cand, _) -> activeObstacles.sumOf { overlapArea(cand, it).toDouble() } }
        ?: (clamped(container.centerX - w / 2f, container.centerY - h / 2f) to "Se desplazó al centro para no tapar etiquetas.")
    return ResolvedWatermarkPlacement(
        rect = best.first,
        wasDisplaced = true,
        displacementReason = best.second
    )
}

/**
 * Calcula el punto central del "Sello central" en el cruce real de la cuadrícula
 * (ej. 2x2, 3x2, 2x3, 3x3, 3x4) o el centro del collage cuando no hay cruce central.
 */
fun computeCenterSealAnchor(
    collageRect: BrandingPlacementRect,
    cols: Int,
    rows: Int,
    sealXPercent: Float = 50f,
    sealYPercent: Float = 50f
): Pair<Float, Float> {
    val safeCols = cols.coerceAtLeast(1)
    val safeRows = rows.coerceAtLeast(1)
    val isDefaultCenter = abs(sealXPercent - 50f) < 0.5f && abs(sealYPercent - 50f) < 0.5f
    if (!isDefaultCenter) {
        return Pair(
            collageRect.left + collageRect.width * (sealXPercent.coerceIn(0f, 100f) / 100f),
            collageRect.top + collageRect.height * (sealYPercent.coerceIn(0f, 100f) / 100f)
        )
    }
    val cellW = collageRect.width / safeCols
    val cellH = collageRect.height / safeRows
    return if (safeCols >= 2 && safeRows >= 2) {
        // Choose intersection closest to geometric center (exact center for even grids like 2x2, 2x4, 3x4)
        val bestCol = (1 until safeCols).minByOrNull { abs(it - safeCols / 2f) } ?: (safeCols / 2)
        val bestRow = (1 until safeRows).minByOrNull { abs(it - safeRows / 2f) } ?: (safeRows / 2)
        Pair(collageRect.left + bestCol * cellW, collageRect.top + bestRow * cellH)
    } else {
        Pair(collageRect.centerX, collageRect.centerY)
    }
}

/**
 * Verifica que el logo procesado sea compatible con el límite de `public_catalog` (~900 KB).
 */
fun shouldEmbedPublicLogoInCatalog(
    currentCatalogBytesWithoutLogo: Int,
    publicLogoDataUri: String,
    existingPublicLogo: String = ""
): String {
    val candidate = publicLogoDataUri.trim().ifBlank { existingPublicLogo.trim() }
    if (candidate.isBlank()) return ""
    if (candidate.length > PUBLIC_LOGO_MAX_DATA_URI_CHARS) return existingPublicLogo.trim().take(PUBLIC_LOGO_MAX_DATA_URI_CHARS)
    val projectedBytes = currentCatalogBytesWithoutLogo + candidate.length
    return if (projectedBytes <= PUBLIC_CATALOG_SAFE_MAX_BYTES) candidate else ""
}

fun brandingLabelForMode(
    config: StoreBrandingConfig,
    storeName: String
): String = when (config.mode) {
    BrandingMode.LOGO -> ""
    BrandingMode.STORE_NAME -> storeName.trim().ifBlank { "Mi tienda" }
    BrandingMode.CUSTOM_PHRASE -> config.customPhrase.trim().take(MAX_BRANDING_PHRASE_CHARS).ifBlank { storeName.trim().ifBlank { "Mi tienda" } }
    BrandingMode.LOGO_AND_NAME -> storeName.trim().ifBlank { "Mi tienda" }
    BrandingMode.NONE -> ""
}

fun estimateRoundedCornerRadius(shape: LogoShape, w: Float, h: Float): Float {
    val minSide = min(w, h)
    return when (shape) {
        LogoShape.NONE -> 0f
        LogoShape.CIRCLE -> minSide / 2f
        LogoShape.ROUNDED_SQUARE -> minSide * 0.22f
        LogoShape.HEXAGON -> 0f
        LogoShape.HANG_TAG -> (minSide * 0.14f).roundToInt().toFloat()
    }
}
