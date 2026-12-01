package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object ProductColorDetector {

    val ALL_COLOR_PRESETS = listOf(
        "Blanco", "Negro", "Gris", "Beige", "Marrón",
        "Rojo", "Bordó", "Rosa", "Coral", "Naranja",
        "Amarillo", "Dorado", "Verde", "Esmeralda", "Turquesa",
        "Azul", "Celeste", "Violeta"
    )

    fun colorNameToColor(name: String): Color = when (name.trim().lowercase()) {
        "blanco" -> Color(0xFFF8FAFC)
        "negro" -> Color(0xFF0F172A)
        "gris" -> Color(0xFF64748B)
        "beige" -> Color(0xFFD6C7AE)
        "marrón", "marron" -> Color(0xFF78350F)
        "rojo" -> Color(0xFFDC2626)
        "bordó", "bordo" -> Color(0xFF881337)
        "rosa" -> Color(0xFFEC4899)
        "coral" -> Color(0xFFF97316)
        "naranja" -> Color(0xFFEA580C)
        "amarillo" -> Color(0xFFEAB308)
        "dorado" -> Color(0xFFD97706)
        "verde" -> Color(0xFF16A34A)
        "esmeralda" -> Color(0xFF064E3B)
        "turquesa" -> Color(0xFF06B6D4)
        "azul" -> Color(0xFF1D4ED8)
        "celeste" -> Color(0xFF38BDF8)
        "violeta" -> Color(0xFF7C3AED)
        else -> Color(0xFF475569)
    }

    suspend fun detectColorsFromUrlOrUri(context: Context, urlOrUri: String): List<String> =
        withContext(Dispatchers.IO) {
            val trimmed = urlOrUri.trim()
            if (trimmed.isBlank()) return@withContext emptyList()
            val bitmap: Bitmap? = when {
                trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true) -> {
                    decodeFromHttpUrl(trimmed)
                }
                else -> {
                    decodeFromContentUri(context, trimmed)
                }
            }
            if (bitmap == null) return@withContext emptyList()
            return@withContext try {
                detectFromBitmap(bitmap)
            } finally {
                bitmap.recycle()
            }
        }

    fun detectFromUriSync(context: Context, uriString: String): List<String> {
        val bitmap = decodeFromContentUri(context, uriString) ?: return emptyList()
        return try {
            detectFromBitmap(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    fun detectFromBitmap(bitmap: Bitmap): List<String> {
        val counts = LinkedHashMap<String, Int>()
        val hsv = FloatArray(3)
        val stepX = (bitmap.width / 28).coerceAtLeast(1)
        val stepY = (bitmap.height / 28).coerceAtLeast(1)

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val px = bitmap.getPixel(x, y)
                if (AndroidColor.alpha(px) >= 160) {
                    AndroidColor.colorToHSV(px, hsv)
                    val colorName = classifyHsv(hsv[0], hsv[1], hsv[2])
                    counts[colorName] = (counts[colorName] ?: 0) + 1
                }
                x += stepX
            }
            y += stepY
        }

        if (counts.isEmpty()) return emptyList()

        val sorted = counts.entries.sortedByDescending { it.value }.map { it.key }
        val nonNeutral = sorted.filter { it != "Blanco" && it != "Gris" }
        val picked = if (nonNeutral.isNotEmpty()) {
            (nonNeutral + sorted).distinct().take(3)
        } else {
            sorted.take(2)
        }
        return picked.take(3)
    }

    private fun classifyHsv(hue: Float, sat: Float, value: Float): String {
        if (value < 0.14f) return "Negro"
        if (sat < 0.14f) {
            return when {
                value >= 0.84f -> "Blanco"
                value >= 0.25f -> "Gris"
                else -> "Negro"
            }
        }
        if (sat in 0.14f..0.38f && value >= 0.68f && hue in 20f..55f) return "Beige"
        if (hue in 15f..42f && value < 0.45f) return "Marrón"

        return when {
            hue < 12f || hue >= 342f -> if (value < 0.46f) "Bordó" else "Rojo"
            hue < 24f -> if (sat > 0.55f && value > 0.72f) "Coral" else "Naranja"
            hue < 42f -> if (sat > 0.45f && value < 0.82f) "Dorado" else "Naranja"
            hue < 68f -> "Amarillo"
            hue < 152f -> if (value < 0.42f) "Esmeralda" else "Verde"
            hue < 185f -> "Turquesa"
            hue < 212f -> "Celeste"
            hue < 258f -> "Azul"
            hue < 305f -> "Violeta"
            else -> "Rosa"
        }
    }

    private fun decodeFromContentUri(context: Context, uriString: String): Bitmap? =
        runCatching {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            val sample = (maxDim / 96).coerceAtLeast(1)
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()

    private fun decodeFromHttpUrl(rawUrl: String): Bitmap? =
        runCatching {
            val conn = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                instanceFollowRedirects = true
            }
            try {
                conn.inputStream.use { stream ->
                    val bytes = stream.readBytes()
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                    val sample = (maxDim / 96).coerceAtLeast(1)
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
}
