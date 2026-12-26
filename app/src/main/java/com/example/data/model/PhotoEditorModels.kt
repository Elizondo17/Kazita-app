package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONObject
import java.security.MessageDigest
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

const val MAX_PRODUCT_GALLERY_PHOTOS = 3
const val MAX_PHOTO_WORKING_DIM_PX = 2048
const val MAX_PHOTO_PREVIEW_DIM_PX = 900
const val MAX_PHOTO_ORIGINAL_DIM_PX = 1600
const val PHOTO_OUTPUT_COMPRESS_QUALITY = 85

enum class CropAspectRatio(val label: String, val ratio: Float?) {
    FREE("Libre", null),
    SQUARE_1_1("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    PORTRAIT_3_4("3:4", 3f / 4f),
    LANDSCAPE_16_9("16:9", 16f / 9f);

    companion object {
        fun fromRaw(raw: String?): CropAspectRatio =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class ProductBgFillMode(val label: String) {
    NONE("Original"),
    WHITE("Blanco"),
    GRAY("Gris"),
    STORE_COLOR("Color de tienda");

    companion object {
        fun fromRaw(raw: String?): ProductBgFillMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

data class NormalizedCropRect(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 1f,
    val bottom: Float = 1f
) {
    val width: Float get() = (right - left).coerceAtLeast(0.05f)
    val height: Float get() = (bottom - top).coerceAtLeast(0.05f)

    fun clamped(): NormalizedCropRect {
        val minSize = 0.08f
        val l = left.coerceIn(0f, 1f - minSize)
        val t = top.coerceIn(0f, 1f - minSize)
        val r = right.coerceIn(l + minSize, 1f)
        val b = bottom.coerceIn(t + minSize, 1f)
        return NormalizedCropRect(l, t, r, b)
    }

    fun isFull(): Boolean =
        abs(left) < 0.005f && abs(top) < 0.005f && abs(right - 1f) < 0.005f && abs(bottom - 1f) < 0.005f
}

@Keep
@IgnoreExtraProperties
data class ProductPhotoEditParams(
    val rotationQuarterTurns: Int = 0,
    val straightenDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val aspectRatioRaw: String = CropAspectRatio.FREE.name,
    val cropLeft: Float = 0f,
    val cropTop: Float = 0f,
    val cropRight: Float = 1f,
    val cropBottom: Float = 1f,
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val warmth: Float = 0f,
    val sharpness: Float = 0f,
    val autoEnhanced: Boolean = false,
    val bgFillModeRaw: String = ProductBgFillMode.NONE.name,
    val bgColorHex: String = ""
) {
    val aspectRatio: CropAspectRatio get() = CropAspectRatio.fromRaw(aspectRatioRaw)
    val bgFillMode: ProductBgFillMode get() = ProductBgFillMode.fromRaw(bgFillModeRaw)
    val cropRect: NormalizedCropRect
        get() = NormalizedCropRect(cropLeft, cropTop, cropRight, cropBottom).clamped()

    fun hasColorAdjustments(): Boolean =
        abs(brightness) > 0.25f ||
            abs(contrast) > 0.25f ||
            abs(saturation) > 0.25f ||
            abs(warmth) > 0.25f ||
            sharpness > 0.25f ||
            autoEnhanced

    fun hasGeometryAdjustments(): Boolean =
        PhotoEditorMath.normalizeQuarterTurns(rotationQuarterTurns) != 0 ||
            abs(straightenDegrees) > 0.05f ||
            flipHorizontal ||
            flipVertical ||
            !cropRect.isFull()

    fun hasAnyEdit(): Boolean =
        hasGeometryAdjustments() || hasColorAdjustments() || bgFillMode != ProductBgFillMode.NONE

    fun resetColor(): ProductPhotoEditParams = copy(
        brightness = 0f,
        contrast = 0f,
        saturation = 0f,
        warmth = 0f,
        sharpness = 0f,
        autoEnhanced = false
    )

    fun withCrop(rect: NormalizedCropRect): ProductPhotoEditParams {
        val c = rect.clamped()
        return copy(cropLeft = c.left, cropTop = c.top, cropRight = c.right, cropBottom = c.bottom)
    }

    fun toJsonString(): String = JSONObject().apply {
        put("rot", PhotoEditorMath.normalizeQuarterTurns(rotationQuarterTurns))
        put("str", straightenDegrees.coerceIn(-15f, 15f).toDouble())
        put("fh", flipHorizontal)
        put("fv", flipVertical)
        put("ar", aspectRatio.name)
        val c = cropRect
        put("cl", c.left.toDouble())
        put("ct", c.top.toDouble())
        put("cr", c.right.toDouble())
        put("cb", c.bottom.toDouble())
        put("br", brightness.coerceIn(-100f, 100f).toDouble())
        put("co", contrast.coerceIn(-100f, 100f).toDouble())
        put("sa", saturation.coerceIn(-100f, 100f).toDouble())
        put("wa", warmth.coerceIn(-100f, 100f).toDouble())
        put("sh", sharpness.coerceIn(0f, 100f).toDouble())
        put("ae", autoEnhanced)
        put("bg", bgFillMode.name)
        put("bgc", bgColorHex)
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): ProductPhotoEditParams {
            if (raw.isNullOrBlank()) return ProductPhotoEditParams()
            return runCatching {
                val o = JSONObject(raw)
                ProductPhotoEditParams(
                    rotationQuarterTurns = PhotoEditorMath.normalizeQuarterTurns(o.optInt("rot", 0)),
                    straightenDegrees = o.optDouble("str", 0.0).toFloat().coerceIn(-15f, 15f),
                    flipHorizontal = o.optBoolean("fh", false),
                    flipVertical = o.optBoolean("fv", false),
                    aspectRatioRaw = o.optString("ar", CropAspectRatio.FREE.name),
                    cropLeft = o.optDouble("cl", 0.0).toFloat(),
                    cropTop = o.optDouble("ct", 0.0).toFloat(),
                    cropRight = o.optDouble("cr", 1.0).toFloat(),
                    cropBottom = o.optDouble("cb", 1.0).toFloat(),
                    brightness = o.optDouble("br", 0.0).toFloat().coerceIn(-100f, 100f),
                    contrast = o.optDouble("co", 0.0).toFloat().coerceIn(-100f, 100f),
                    saturation = o.optDouble("sa", 0.0).toFloat().coerceIn(-100f, 100f),
                    warmth = o.optDouble("wa", 0.0).toFloat().coerceIn(-100f, 100f),
                    sharpness = o.optDouble("sh", 0.0).toFloat().coerceIn(0f, 100f),
                    autoEnhanced = o.optBoolean("ae", false),
                    bgFillModeRaw = o.optString("bg", ProductBgFillMode.NONE.name),
                    bgColorHex = o.optString("bgc", "")
                )
            }.getOrDefault(ProductPhotoEditParams())
        }
    }
}

data class ExifTransform(
    val rotationDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
)

data class AutoEnhanceSuggestion(
    val brightness: Float,
    val contrast: Float,
    val saturation: Float
)

data class StoredProductPhotoMeta(
    val originalPath: String = "",
    val currentPath: String = "",
    val photoVersion: String = "",
    val editParams: ProductPhotoEditParams = ProductPhotoEditParams(),
    val originalMissingDueToSpace: Boolean = false
)

data class PhotoSaveOutcome(
    val savedUri: String,
    val originalUri: String,
    val photoVersion: String,
    val savedOriginal: Boolean,
    val lowSpaceWarning: Boolean,
    val editParams: ProductPhotoEditParams
)

data class BatchPhotoEditResult(
    val totalAttempted: Int,
    val succeededCount: Int,
    val failedCount: Int,
    val lowSpaceCount: Int,
    val updatedPhotosByProductId: Map<String, Pair<String, String>> // productId -> (newUrl, newVersion)
)

/**
 * Matemática pura del editor de fotos (100% testeable en JVM sin emulador).
 */
object PhotoEditorMath {
    const val EXIF_NORMAL = 1
    const val EXIF_FLIP_HORIZONTAL = 2
    const val EXIF_ROTATE_180 = 3
    const val EXIF_FLIP_VERTICAL = 4
    const val EXIF_TRANSPOSE = 5
    const val EXIF_ROTATE_90 = 6
    const val EXIF_TRANSVERSE = 7
    const val EXIF_ROTATE_270 = 8

    fun normalizeQuarterTurns(turns: Int): Int = ((turns % 4) + 4) % 4

    fun exifOrientationToTransform(orientation: Int): ExifTransform = when (orientation) {
        EXIF_ROTATE_90 -> ExifTransform(rotationDegrees = 90f)
        EXIF_ROTATE_180 -> ExifTransform(rotationDegrees = 180f)
        EXIF_ROTATE_270 -> ExifTransform(rotationDegrees = 270f)
        EXIF_FLIP_HORIZONTAL -> ExifTransform(flipHorizontal = true)
        EXIF_FLIP_VERTICAL -> ExifTransform(flipVertical = true)
        EXIF_TRANSPOSE -> ExifTransform(rotationDegrees = 90f, flipHorizontal = true)
        EXIF_TRANSVERSE -> ExifTransform(rotationDegrees = 270f, flipHorizontal = true)
        else -> ExifTransform()
    }

    /**
     * Calcula la escala mínima >= 1.0 necesaria para girar una imagen (w x h) por `angleDegrees`
     * y recortar un rectángulo inscrito del mismo aspecto sin dejar bordes vacíos en las esquinas.
     */
    fun computeStraightenZoomFactor(width: Float, height: Float, angleDegrees: Float): Float {
        val w = width.coerceAtLeast(1f)
        val h = height.coerceAtLeast(1f)
        val rad = abs(angleDegrees).toDouble() * PI / 180.0
        if (rad < 1e-5) return 1f
        val c = abs(cos(rad))
        val s = abs(sin(rad))
        val scaleW = c + s * (h / w)
        val scaleH = c + s * (w / h)
        return max(scaleW, scaleH).toFloat().coerceAtLeast(1f)
    }

    /**
     * Fracción (0..1] del ancho/alto original que queda visible al aplicar enderezado sin bordes vacíos.
     */
    fun computeInscribedRectFraction(width: Float, height: Float, angleDegrees: Float): Float =
        (1f / computeStraightenZoomFactor(width, height, angleDegrees)).coerceIn(0.1f, 1f)

    /**
     * Devuelve un rectángulo normalizado (0..1) centrado con la proporción indicada sobre la imagen.
     */
    fun computeCenteredCropRect(
        imageWidth: Float,
        imageHeight: Float,
        aspect: CropAspectRatio
    ): NormalizedCropRect {
        val targetRatio = aspect.ratio ?: return NormalizedCropRect()
        val w = imageWidth.coerceAtLeast(1f)
        val h = imageHeight.coerceAtLeast(1f)
        val currentRatio = w / h
        return if (currentRatio > targetRatio) {
            // Imagen más ancha: recortar laterales
            val newWFrac = (targetRatio / currentRatio).coerceIn(0.08f, 1f)
            val left = (1f - newWFrac) / 2f
            NormalizedCropRect(left, 0f, left + newWFrac, 1f)
        } else {
            // Imagen más alta: recortar arriba/abajo
            val newHFrac = (currentRatio / targetRatio).coerceIn(0.08f, 1f)
            val top = (1f - newHFrac) / 2f
            NormalizedCropRect(0f, top, 1f, top + newHFrac)
        }
    }

    /**
     * Convierte un rectángulo normalizado del espacio rotado al espacio de píxeles sin bordes vacíos,
     * teniendo en cuenta el zoom automático del ángulo de enderezado.
     */
    fun computeSafeCropPixels(
        rotatedWidth: Int,
        rotatedHeight: Int,
        straightenDegrees: Float,
        cropRect: NormalizedCropRect
    ): IntArray {
        val rw = rotatedWidth.coerceAtLeast(1).toFloat()
        val rh = rotatedHeight.coerceAtLeast(1).toFloat()
        val safeFrac = computeInscribedRectFraction(rw, rh, straightenDegrees)
        val safeW = rw * safeFrac
        val safeH = rh * safeFrac
        val safeLeft = (rw - safeW) / 2f
        val safeTop = (rh - safeH) / 2f
        val c = cropRect.clamped()
        val x = (safeLeft + c.left * safeW).toInt().coerceIn(0, rotatedWidth.coerceAtLeast(1) - 1)
        val y = (safeTop + c.top * safeH).toInt().coerceIn(0, rotatedHeight.coerceAtLeast(1) - 1)
        val maxW = rotatedWidth.coerceAtLeast(1) - x
        val maxH = rotatedHeight.coerceAtLeast(1) - y
        val w = (c.width * safeW).toInt().coerceIn(1, maxW.coerceAtLeast(1))
        val h = (c.height * safeH).toInt().coerceIn(1, maxH.coerceAtLeast(1))
        return intArrayOf(x, y, w, h)
    }

    /**
     * Construye una matriz de color 4x5 compatible con `android.graphics.ColorMatrix` y Compose `ColorMatrix`.
     * Combina brillo (-100..100), contraste (-100..100), saturación (-100..100) y calidez (-100..100).
     */
    fun buildColorMatrixValues(
        brightness: Float = 0f,
        contrast: Float = 0f,
        saturation: Float = 0f,
        warmth: Float = 0f
    ): FloatArray {
        val b = brightness.coerceIn(-100f, 100f) * 1.15f // -115..+115 offset
        val c = (1f + contrast.coerceIn(-100f, 100f) / 100f * 0.85f).coerceIn(0.15f, 1.85f)
        val t = 128f * (1f - c) + b
        val s = (1f + saturation.coerceIn(-100f, 100f) / 100f).coerceIn(0f, 2f)
        val w = warmth.coerceIn(-100f, 100f) / 100f // -1 fría .. +1 cálida

        // Pesos de luminancia Rec. 709 para saturación
        val lumR = 0.2126f
        val lumG = 0.7152f
        val lumB = 0.0722f
        val invS = 1f - s

        // Matriz de saturación
        val sat = floatArrayOf(
            invS * lumR + s, invS * lumG, invS * lumB, 0f, 0f,
            invS * lumR, invS * lumG + s, invS * lumB, 0f, 0f,
            invS * lumR, invS * lumG, invS * lumB + s, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        // Matriz de contraste + brillo + calidez (calidez mueve R+/B- sin quemar verde)
        val rGain = (1f + w * 0.14f).coerceIn(0.84f, 1.16f)
        val gGain = (1f + w * 0.02f).coerceIn(0.96f, 1.04f)
        val bGain = (1f - w * 0.14f).coerceIn(0.84f, 1.16f)

        val bcw = floatArrayOf(
            c * rGain, 0f, 0f, 0f, t,
            0f, c * gGain, 0f, 0f, t,
            0f, 0f, c * bGain, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )

        return multiplyColorMatrices(bcw, sat)
    }

    fun multiplyColorMatrices(a: FloatArray, b: FloatArray): FloatArray {
        val out = FloatArray(20)
        for (row in 0..3) {
            val ro = row * 5
            for (col in 0..4) {
                var sum = a[ro] * b[col] +
                    a[ro + 1] * b[5 + col] +
                    a[ro + 2] * b[10 + col] +
                    a[ro + 3] * b[15 + col]
                if (col == 4) {
                    sum += a[ro + 4]
                }
                out[ro + col] = sum
            }
        }
        return out
    }

    /**
     * Estiramiento suave del histograma (percentiles 2% y 98%) sin sobreprocesar.
     */
    fun computeAutoEnhanceFromHistogram(histogram: IntArray, totalPixels: Int): AutoEnhanceSuggestion {
        if (histogram.size < 256 || totalPixels <= 0) {
            return AutoEnhanceSuggestion(brightness = 0f, contrast = 0f, saturation = 0f)
        }
        val lowTarget = (totalPixels * 0.02f).toInt().coerceAtLeast(1)
        val highTarget = (totalPixels * 0.98f).toInt().coerceAtLeast(lowTarget)
        var acc = 0
        var low = 0
        var high = 255
        var foundLow = false
        for (i in 0..255) {
            acc += histogram[i]
            if (!foundLow && acc >= lowTarget) {
                low = i
                foundLow = true
            }
            if (acc >= highTarget) {
                high = i
                break
            }
        }
        val span = (high - low).coerceAtLeast(24)
        // Solo aplicamos corrección moderada para evitar aspecto artificial
        val targetContrast = ((228f / span.toFloat()) - 1f) * 58f
        val contrast = targetContrast.coerceIn(-12f, 28f)
        val mid = (low + high) / 2f
        val brightness = ((132f - mid) * 0.28f).coerceIn(-16f, 20f)
        val saturation = if (contrast > 4f) 10f else 6f
        return AutoEnhanceSuggestion(
            brightness = brightness,
            contrast = contrast,
            saturation = saturation
        )
    }

    /**
     * Calcula una versión estable y corta (10 hex chars) para invalidar miniaturas/cachés
     * al editar o reemplazar una foto.
     */
    fun computePhotoVersion(contentBytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(contentBytes)
        val sb = StringBuilder(10)
        for (i in 0 until 5) {
            sb.append((digest[i].toInt() and 0xFF).toString(16).padStart(2, '0'))
        }
        return sb.toString()
    }

    fun computePhotoVersionFromParams(sourceId: String, params: ProductPhotoEditParams, timestampMs: Long = 0L): String {
        val raw = "${sourceId.trim()}|${params.toJsonString()}|$timestampMs"
        return computePhotoVersion(raw.toByteArray(Charsets.UTF_8))
    }

    fun resolveGalleryList(photoUrl: String, galleryPhotos: List<String>): List<String> {
        val cleanPrimary = photoUrl.trim()
        val combined = buildList {
            if (cleanPrimary.isNotEmpty()) add(cleanPrimary)
            galleryPhotos.forEach { raw ->
                val c = raw.trim()
                if (c.isNotEmpty() && c !in this) add(c)
            }
        }
        return combined.take(MAX_PRODUCT_GALLERY_PHOTOS)
    }

    fun reorderGallery(list: List<String>, fromIndex: Int, toIndex: Int): List<String> {
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return list
        val mutable = list.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable.take(MAX_PRODUCT_GALLERY_PHOTOS)
    }

    fun setCoverPhoto(list: List<String>, index: Int): List<String> = reorderGallery(list, index, 0)
}
