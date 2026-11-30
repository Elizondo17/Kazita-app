package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs

data class ExtractedLogoPalette(
    val primaryHex: Long,
    val accentHex: Long
)

object LogoColorExtractor {

    /**
     * Extracts a dominant structural primary color and a contrasting vibrant accent color
     * from a store logo image Uri, falling back safely if decoding fails.
     */
    fun extractFromUri(context: Context, uriString: String): ExtractedLogoPalette? {
        if (uriString.isBlank()) return null
        return runCatching {
            val uri = Uri.parse(uriString)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
            val sampleSize = (maxDim / 96).coerceAtLeast(1)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null
            val palette = extractFromBitmap(bitmap)
            bitmap.recycle()
            palette
        }.getOrNull()
    }

    fun extractFromBitmap(bitmap: Bitmap): ExtractedLogoPalette {
        val buckets = HashMap<Int, Int>()
        val hsv = FloatArray(3)
        val stepX = (bitmap.width / 32).coerceAtLeast(1)
        val stepY = (bitmap.height / 32).coerceAtLeast(1)

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val px = bitmap.getPixel(x, y)
                val alpha = AndroidColor.alpha(px)
                if (alpha >= 180) {
                    AndroidColor.colorToHSV(px, hsv)
                    val sat = hsv[1]
                    val value = hsv[2]
                    // Skip near-white or near-black background noise
                    val isNearGrayBg = sat < 0.14f && (value > 0.85f || value < 0.10f)
                    if (!isNearGrayBg) {
                        // Quantize hue/sat/val into 16-level buckets
                        val qR = (AndroidColor.red(px) / 24) * 24 + 12
                        val qG = (AndroidColor.green(px) / 24) * 24 + 12
                        val qB = (AndroidColor.blue(px) / 24) * 24 + 12
                        val quantized = AndroidColor.rgb(
                            qR.coerceIn(0, 255),
                            qG.coerceIn(0, 255),
                            qB.coerceIn(0, 255)
                        )
                        buckets[quantized] = (buckets[quantized] ?: 0) + 1
                    }
                }
                x += stepX
            }
            y += stepY
        }

        if (buckets.isEmpty()) {
            return ExtractedLogoPalette(0xFF064E3B, 0xFFF97316)
        }

        val sorted = buckets.entries.sortedByDescending { it.value }.map { it.key }
        val rawPrimary = sorted.first()
        val primaryHsv = FloatArray(3)
        AndroidColor.colorToHSV(rawPrimary, primaryHsv)
        // Ensure structural primary is deep enough for white header text
        if (primaryHsv[2] > 0.55f) primaryHsv[2] = 0.42f
        if (primaryHsv[1] < 0.30f) primaryHsv[1] = 0.45f
        val primaryInt = AndroidColor.HSVToColor(primaryHsv)

        // Pick a vibrant contrasting color for accent
        val rawAccent = sorted.firstOrNull { candidate ->
            val cHsv = FloatArray(3)
            AndroidColor.colorToHSV(candidate, cHsv)
            val hueDiff = abs(cHsv[0] - primaryHsv[0])
            val circularHueDiff = minOf(hueDiff, 360f - hueDiff)
            circularHueDiff >= 35f && cHsv[1] >= 0.35f
        } ?: run {
            val compHsv = floatArrayOf((primaryHsv[0] + 165f) % 360f, 0.85f, 0.92f)
            AndroidColor.HSVToColor(compHsv)
        }

        val accentHsv = FloatArray(3)
        AndroidColor.colorToHSV(rawAccent, accentHsv)
        accentHsv[1] = accentHsv[1].coerceAtLeast(0.68f)
        accentHsv[2] = accentHsv[2].coerceIn(0.65f, 0.95f)
        val accentInt = AndroidColor.HSVToColor(accentHsv)

        return ExtractedLogoPalette(
            primaryHex = (0xFF000000L or (primaryInt.toLong() and 0x00FFFFFFL)),
            accentHex = (0xFF000000L or (accentInt.toLong() and 0x00FFFFFFL))
        )
    }

    /**
     * Picks high-contrast foreground text/icon color (white or dark slate) for any background color.
     */
    fun contrastingContentColor(background: Color): Color {
        return if (background.luminance() > 0.42f) Color(0xFF0F172A) else Color.White
    }

    fun darkenForSurface(color: Color, factor: Float = 0.78f): Color {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(color.toArgb(), hsv)
        hsv[2] = (hsv[2] * factor).coerceIn(0.14f, 0.60f)
        return Color(AndroidColor.HSVToColor(hsv))
    }
}
