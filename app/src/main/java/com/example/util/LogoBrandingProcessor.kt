package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.data.model.LogoBackground
import com.example.data.model.LogoBorderColorMode
import com.example.data.model.LogoColorVariant
import com.example.data.model.LogoShape
import com.example.data.model.LogoSizeQualityReport
import com.example.data.model.MAX_BRANDING_UPSCALE_FACTOR
import com.example.data.model.PUBLIC_LOGO_MAX_BYTES
import com.example.data.model.PUBLIC_LOGO_MAX_PX
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.chooseAutoVariantWithHysteresis
import com.example.data.model.needsAutoBackdropForOriginal
import com.example.data.model.validateLogoQuality
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

object LogoBrandingProcessor {

    data class ProcessedLogoResult(
        val bitmap: Bitmap,
        val originalWidthPx: Int,
        val originalHeightPx: Int,
        val qualityReport: LogoSizeQualityReport,
        val avgLuminance: Double
    )

    /**
     * Carga un logo local o HTTP con límite de tamaño y valida calidad mínima (512 px).
     */
    fun loadRawLogoSafely(
        context: Context,
        logoUri: String,
        maxSidePx: Int = 1024
    ): Pair<Bitmap, LogoSizeQualityReport>? {
        val clean = logoUri.trim()
        if (clean.isBlank()) return null
        return runCatching {
            val bytes = when {
                clean.startsWith("data:image/", ignoreCase = true) -> {
                    val idx = clean.indexOf(',')
                    if (idx < 0) return null
                    Base64.decode(clean.substring(idx + 1), Base64.DEFAULT)
                }
                clean.startsWith("content://") || clean.startsWith("file://") -> {
                    context.contentResolver.openInputStream(Uri.parse(clean))?.use { it.readBytes() }
                }
                File(clean).exists() -> File(clean).readBytes()
                else -> null
            } ?: return null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val quality = validateLogoQuality(bounds.outWidth, bounds.outHeight)

            var sample = 1
            while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxSidePx * 2) {
                sample *= 2
            }
            val decoded = BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
            ) ?: return null

            val scaled = if (max(decoded.width, decoded.height) > maxSidePx) {
                val ratio = maxSidePx.toFloat() / max(decoded.width, decoded.height).toFloat()
                val dstW = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
                val dstH = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, dstW, dstH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else decoded
            scaled to quality
        }.getOrNull()
    }

    /**
     * Quita SOLO el fondo blanco conectado con los bordes mediante flood-fill (BFS),
     * suavizando el borde y preservando los blancos internos del logo.
     */
    fun removeConnectedWhiteBackground(
        source: Bitmap,
        threshold: Int = 245,
        featherRange: Int = 24
    ): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= 0 || h <= 0) return source
        val safeThresh = threshold.coerceIn(180, 255)
        val softLow = (safeThresh - featherRange.coerceAtLeast(1)).coerceAtLeast(120)

        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)
        val visited = BooleanArray(w * h)
        val queue = ArrayDeque<Int>()

        fun isBgCandidate(idx: Int): Boolean {
            val c = pixels[idx]
            val a = Color.alpha(c)
            if (a <= 12) return true
            val r = Color.red(c)
            val g = Color.green(c)
            val b = Color.blue(c)
            val minCh = min(r, min(g, b))
            val spread = max(r, max(g, b)) - minCh
            return minCh >= softLow && spread <= 28
        }

        fun enqueueIfBg(x: Int, y: Int) {
            if (x < 0 || y < 0 || x >= w || y >= h) return
            val idx = y * w + x
            if (!visited[idx] && isBgCandidate(idx)) {
                visited[idx] = true
                queue.add(idx)
            }
        }

        for (x in 0 until w) {
            enqueueIfBg(x, 0)
            enqueueIfBg(x, h - 1)
        }
        for (y in 1 until h - 1) {
            enqueueIfBg(0, y)
            enqueueIfBg(w - 1, y)
        }

        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            val x = idx % w
            val y = idx / w
            enqueueIfBg(x - 1, y)
            enqueueIfBg(x + 1, y)
            enqueueIfBg(x, y - 1)
            enqueueIfBg(x, y + 1)
        }

        for (idx in pixels.indices) {
            if (!visited[idx]) continue
            val c = pixels[idx]
            val a = Color.alpha(c)
            if (a <= 12) {
                pixels[idx] = Color.TRANSPARENT
                continue
            }
            val r = Color.red(c)
            val g = Color.green(c)
            val b = Color.blue(c)
            val minCh = min(r, min(g, b))
            if (minCh >= safeThresh) {
                pixels[idx] = Color.TRANSPARENT
            } else {
                // Edge feathering for anti-aliased transition
                val t = ((safeThresh - minCh).toFloat() / max(1, safeThresh - softLow).toFloat()).coerceIn(0f, 1f)
                val nextA = (a * t).roundToInt().coerceIn(0, 255)
                pixels[idx] = Color.argb(nextA, r, g, b)
            }
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    /**
     * Detecta el rectángulo real de contenido (ignorando transparencia y blanco de fondo)
     * y recorta dejando 2% de relleno por lado.
     */
    fun cropLogoMargins(
        source: Bitmap,
        paddingFraction: Float = 0.02f,
        whiteThreshold: Int = 245
    ): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= 2 || h <= 2) return source
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        val safeWhite = whiteThreshold.coerceIn(200, 255)

        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w) {
                val c = pixels[rowOff + x]
                val a = Color.alpha(c)
                if (a <= 15) continue
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                val isNearWhite = r >= safeWhite && g >= safeWhite && b >= safeWhite
                if (!isNearWhite) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX < minX || maxY < minY) return source

        val contentW = maxX - minX + 1
        val contentH = maxY - minY + 1
        val padPx = (max(contentW, contentH) * paddingFraction.coerceIn(0f, 0.2f)).roundToInt()
        val left = (minX - padPx).coerceAtLeast(0)
        val top = (minY - padPx).coerceAtLeast(0)
        val right = (maxX + 1 + padPx).coerceAtMost(w)
        val bottom = (maxY + 1 + padPx).coerceAtMost(h)
        val outW = (right - left).coerceAtLeast(1)
        val outH = (bottom - top).coerceAtLeast(1)
        if (outW == w && outH == h) return source
        return Bitmap.createBitmap(source, left, top, outW, outH)
    }

    /**
     * Genera versión monocroma (Blanco o Negro) usando el canal alfa como máscara.
     */
    fun createTintVariant(source: Bitmap, tintColor: Int): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    fun calculateBitmapLuminance(bitmap: Bitmap, zone: RectF? = null): Double {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return 0.5
        val left = (zone?.left?.toInt() ?: 0).coerceIn(0, w - 1)
        val top = (zone?.top?.toInt() ?: 0).coerceIn(0, h - 1)
        val right = (zone?.right?.toInt() ?: w).coerceIn(left + 1, w)
        val bottom = (zone?.bottom?.toInt() ?: h).coerceIn(top + 1, h)
        val stepX = max(1, (right - left) / 16)
        val stepY = max(1, (bottom - top) / 16)

        var weightedSum = 0.0
        var totalWeight = 0.0
        var y = top
        while (y < bottom) {
            var x = left
            while (x < right) {
                val c = bitmap.getPixel(x, y)
                val a = Color.alpha(c) / 255.0
                if (a > 0.05) {
                    val lum = (0.2126 * Color.red(c) + 0.7152 * Color.green(c) + 0.0722 * Color.blue(c)) / 255.0
                    weightedSum += lum * a
                    totalWeight += a
                }
                x += stepX
            }
            y += stepY
        }
        return if (totalWeight > 0.0) (weightedSum / totalWeight).coerceIn(0.0, 1.0) else 0.5
    }

    fun processLogoBitmap(
        raw: Bitmap,
        qualityReport: LogoSizeQualityReport,
        config: StoreBrandingConfig
    ): ProcessedLogoResult {
        var current = raw
        if (config.removeWhiteBg) {
            current = removeConnectedWhiteBackground(current, config.whiteBgThreshold)
        }
        if (config.autoCropMargins) {
            current = cropLogoMargins(current, paddingFraction = 0.02f, whiteThreshold = config.whiteBgThreshold)
        }
        val avgLum = calculateBitmapLuminance(current)
        return ProcessedLogoResult(
            bitmap = current,
            originalWidthPx = raw.width,
            originalHeightPx = raw.height,
            qualityReport = qualityReport,
            avgLuminance = avgLum
        )
    }

    /**
     * Genera un logo compacto (PNG o WEBP <= 256 px y <= 30 KB) ya recortado y limpio
     * para incluirlo como `publicLogo` en `public_catalog`.
     */
    fun encodePublicLogoDataUri(
        processed: Bitmap,
        maxSidePx: Int = PUBLIC_LOGO_MAX_PX,
        maxBytes: Int = PUBLIC_LOGO_MAX_BYTES
    ): String {
        val ratio = min(1f, maxSidePx.toFloat() / max(processed.width, processed.height).coerceAtLeast(1).toFloat())
        val targetW = (processed.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (processed.height * ratio).roundToInt().coerceAtLeast(1)
        val scaled = if (targetW != processed.width || targetH != processed.height) {
            Bitmap.createScaledBitmap(processed, targetW, targetH, true)
        } else processed

        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.PNG
        }
        var effectiveMime = if (format == Bitmap.CompressFormat.PNG) "image/png" else "image/webp"
        val out = ByteArrayOutputStream()
        var quality = 86
        var bytes: ByteArray
        do {
            out.reset()
            scaled.compress(format, quality, out)
            bytes = out.toByteArray()
            quality -= 12
        } while (bytes.size > maxBytes && format != Bitmap.CompressFormat.PNG && quality >= 30)

        if (bytes.size > maxBytes) {
            // Fallback: shrink dimensions further as PNG
            val shrink = (maxBytes.toFloat() / bytes.size.toFloat()).coerceIn(0.45f, 0.85f)
            val s2 = Bitmap.createScaledBitmap(
                scaled,
                (scaled.width * shrink).roundToInt().coerceAtLeast(32),
                (scaled.height * shrink).roundToInt().coerceAtLeast(32),
                true
            )
            out.reset()
            s2.compress(Bitmap.CompressFormat.PNG, 100, out)
            bytes = out.toByteArray()
            effectiveMime = "image/png"
            if (s2 !== scaled) s2.recycle()
        }
        if (scaled !== processed) scaled.recycle()
        if (bytes.size > maxBytes) return ""
        return "data:$effectiveMime;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    /**
     * Construye el Path para cualquiera de las 5 formas de logo.
     */
    fun buildShapePath(shape: LogoShape, rect: RectF): Path = Path().apply {
        val w = rect.width()
        val h = rect.height()
        val minSide = min(w, h)
        when (shape) {
            LogoShape.NONE -> addRect(rect, Path.Direction.CW)
            LogoShape.CIRCLE -> addOval(rect, Path.Direction.CW)
            LogoShape.ROUNDED_SQUARE -> addRoundRect(rect, minSide * 0.22f, minSide * 0.22f, Path.Direction.CW)
            LogoShape.HEXAGON -> {
                val cx = rect.centerX()
                val cy = rect.centerY()
                val rx = w / 2f
                val ry = h / 2f
                for (i in 0..5) {
                    val angle = Math.toRadians((60 * i - 30).toDouble())
                    val x = (cx + rx * cos(angle)).toFloat()
                    val y = (cy + ry * sin(angle)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            LogoShape.HANG_TAG -> {
                val radius = minSide * 0.14f
                addRoundRect(rect, radius, radius, Path.Direction.CW)
                // Punch hole near top center (even-odd fill creates real transparent hole)
                val holeRadius = (minSide * 0.065f).coerceIn(2.5f, 12f)
                val holeCy = rect.top + holeRadius * 2.1f
                fillType = Path.FillType.EVEN_ODD
                addCircle(rect.centerX(), holeCy, holeRadius, Path.Direction.CW)
            }
        }
    }

    /**
     * Dibuja la marca (logo, nombre, frase o logo+nombre) con su forma, fondo, borde,
     * relleno interno, sombra suave, opacidad y contraste automático.
     */
    fun drawBrandedMark(
        canvas: Canvas,
        rect: RectF,
        config: StoreBrandingConfig,
        logoBitmap: Bitmap?,
        storeName: String,
        storePrimaryColor: Int,
        storeAccentColor: Int,
        zoneLuminance: Double,
        previousAutoLightLogo: Boolean? = null,
        logoAvgLuminance: Double = 0.5,
        overrideOpacity: Float? = null,
        overrideShape: LogoShape? = null,
        forceLogoOnly: Boolean = false
    ): Boolean {
        val alphaFloat = (overrideOpacity ?: (config.opacityPercent / 100f)).coerceIn(0.05f, 1f)
        val alphaInt = (alphaFloat * 255f).roundToInt()
        val shape = overrideShape ?: config.shape
        val bg = config.background
        val path = buildShapePath(shape, rect)

        val autoUseLight = chooseAutoVariantWithHysteresis(zoneLuminance, previousAutoLightLogo)
        val needsBackdrop = bg == LogoBackground.TRANSPARENT &&
            config.colorVariant == LogoColorVariant.ORIGINAL &&
            logoBitmap != null &&
            needsAutoBackdropForOriginal(logoAvgLuminance, zoneLuminance)

        val effectiveBg = when {
            needsBackdrop -> if (zoneLuminance < 0.52) LogoBackground.WHITE else LogoBackground.BLACK
            else -> bg
        }

        // Container fill + optional soft shadow
        if (effectiveBg != LogoBackground.TRANSPARENT || (shape != LogoShape.NONE && config.borderWidthPx > 0f)) {
            canvas.save()
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = when (effectiveBg) {
                    LogoBackground.TRANSPARENT -> Color.TRANSPARENT
                    LogoBackground.WHITE -> Color.argb(alphaInt, 255, 255, 255)
                    LogoBackground.BLACK -> Color.argb(alphaInt, 15, 23, 42)
                    LogoBackground.STORE_COLOR -> Color.argb(alphaInt, Color.red(storePrimaryColor), Color.green(storePrimaryColor), Color.blue(storePrimaryColor))
                    LogoBackground.GLASS -> Color.argb((alphaInt * 0.42f).roundToInt(), 255, 255, 255)
                }
                if (config.softShadow && effectiveBg != LogoBackground.TRANSPARENT) {
                    setShadowLayer(8f, 0f, 3f, Color.argb((alphaInt * 0.38f).roundToInt(), 0, 0, 0))
                }
            }
            if (effectiveBg != LogoBackground.TRANSPARENT) {
                canvas.drawPath(path, fillPaint)
            }
            canvas.restore()
        }

        // Container border
        val strokeColor = when {
            config.borderWidthPx > 0f && config.borderColorMode != LogoBorderColorMode.NONE -> when (config.borderColorMode) {
                LogoBorderColorMode.STORE_PRIMARY -> storePrimaryColor
                LogoBorderColorMode.STORE_ACCENT -> storeAccentColor
                LogoBorderColorMode.WHITE -> Color.WHITE
                LogoBorderColorMode.BLACK -> Color.parseColor("#0F172A")
                LogoBorderColorMode.NONE -> Color.TRANSPARENT
            }
            effectiveBg == LogoBackground.GLASS -> Color.argb(180, 255, 255, 255)
            else -> Color.TRANSPARENT
        }
        val strokeWidth = when {
            config.borderWidthPx > 0f && config.borderColorMode != LogoBorderColorMode.NONE -> config.borderWidthPx.coerceIn(0.5f, 6f)
            effectiveBg == LogoBackground.GLASS -> 1.5f
            else -> 0f
        }
        if (strokeWidth > 0f && strokeColor != Color.TRANSPARENT) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
                color = Color.argb(alphaInt, Color.red(strokeColor), Color.green(strokeColor), Color.blue(strokeColor))
            }
            canvas.drawPath(path, borderPaint)
        }

        // Inner content rect respecting padding and hang-tag punch hole
        val padFrac = if (effectiveBg == LogoBackground.TRANSPARENT && shape == LogoShape.NONE) 0f else (config.innerPaddingPercent / 100f)
        val padX = rect.width() * padFrac
        val padY = rect.height() * padFrac
        val holeExtraTop = if (shape == LogoShape.HANG_TAG) min(rect.width(), rect.height()) * 0.16f else 0f
        val innerRect = RectF(
            rect.left + padX,
            rect.top + padY + holeExtraTop,
            rect.right - padX,
            rect.bottom - padY
        )

        val bgLuminance = when (effectiveBg) {
            LogoBackground.WHITE -> 0.96
            LogoBackground.BLACK -> 0.06
            LogoBackground.STORE_COLOR -> (0.2126 * Color.red(storePrimaryColor) + 0.7152 * Color.green(storePrimaryColor) + 0.0722 * Color.blue(storePrimaryColor)) / 255.0
            LogoBackground.GLASS -> zoneLuminance * 0.58 + 0.42
            LogoBackground.TRANSPARENT -> zoneLuminance
        }
        val lightOnBg = chooseAutoVariantWithHysteresis(bgLuminance, previousAutoLightLogo)
        val resolvedTextColor = if (lightOnBg) Color.WHITE else Color.parseColor("#0F172A")

        val mode = if (forceLogoOnly) com.example.data.model.BrandingMode.LOGO else config.mode
        val showLogo = logoBitmap != null && !logoBitmap.isRecycled &&
            (mode == com.example.data.model.BrandingMode.LOGO || mode == com.example.data.model.BrandingMode.LOGO_AND_NAME)
        val label = when {
            forceLogoOnly -> ""
            mode == com.example.data.model.BrandingMode.CUSTOM_PHRASE -> config.customPhrase.trim().ifBlank { storeName }
            mode == com.example.data.model.BrandingMode.STORE_NAME -> storeName.ifBlank { "Mi tienda" }
            mode == com.example.data.model.BrandingMode.LOGO_AND_NAME -> storeName.ifBlank { "Mi tienda" }
            !showLogo && mode == com.example.data.model.BrandingMode.LOGO -> storeName.ifBlank { "Mi tienda" }
            else -> ""
        }

        canvas.save()
        if (shape != LogoShape.NONE) {
            canvas.clipPath(path)
        }

        if (showLogo && logoBitmap != null) {
            val logoTarget = if (label.isNotBlank()) {
                RectF(innerRect.left, innerRect.top, innerRect.right, innerRect.top + innerRect.height() * 0.68f)
            } else innerRect

            val tintFilter = when (config.colorVariant) {
                LogoColorVariant.ORIGINAL -> null
                LogoColorVariant.WHITE -> PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)
                LogoColorVariant.BLACK -> PorterDuffColorFilter(Color.parseColor("#0F172A"), PorterDuff.Mode.SRC_IN)
                LogoColorVariant.AUTO -> if (lightOnBg) {
                    PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)
                } else {
                    PorterDuffColorFilter(Color.parseColor("#0F172A"), PorterDuff.Mode.SRC_IN)
                }
            }
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = alphaInt
                colorFilter = tintFilter
                if (config.softShadow && effectiveBg == LogoBackground.TRANSPARENT) {
                    setShadowLayer(4f, 0f, 2f, Color.argb((alphaInt * 0.35f).roundToInt(), 0, 0, 0))
                }
            }
            drawFitScaledMax15(canvas, logoBitmap, logoTarget, bmpPaint)
        }

        if (label.isNotBlank()) {
            val textBoxTop = if (showLogo) innerRect.top + innerRect.height() * 0.68f else innerRect.top
            val textBoxH = (innerRect.bottom - textBoxTop).coerceAtLeast(10f)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(alphaInt, Color.red(resolvedTextColor), Color.green(resolvedTextColor), Color.blue(resolvedTextColor))
                textSize = (textBoxH * if (showLogo) 0.56f else 0.42f).coerceIn(10f, 44f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                if (effectiveBg == LogoBackground.TRANSPARENT && config.softShadow) {
                    setShadowLayer(4f, 0f, 1.5f, Color.argb((alphaInt * 0.65f).roundToInt(), if (lightOnBg) 0 else 255, if (lightOnBg) 0 else 255, if (lightOnBg) 0 else 255))
                }
            }
            val clipped = clipText(label, textPaint, innerRect.width() - 6f)
            val ty = textBoxTop + textBoxH / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(clipped, innerRect.centerX(), ty, textPaint)
        }

        canvas.restore()
        return autoUseLight
    }

    /**
     * Dibuja un bitmap centrado respetando relación de aspecto, reduciendo con filtrado
     * y sin ampliar jamás más de 1.5x respecto al tamaño original.
     */
    private fun drawFitScaledMax15(canvas: Canvas, bmp: Bitmap, dst: RectF, paint: Paint) {
        if (bmp.isRecycled || bmp.width <= 0 || bmp.height <= 0 || dst.width() <= 0f || dst.height() <= 0f) return
        val rawScale = min(dst.width() / bmp.width.toFloat(), dst.height() / bmp.height.toFloat())
        val scale = rawScale.coerceAtMost(MAX_BRANDING_UPSCALE_FACTOR)
        val drawW = bmp.width * scale
        val drawH = bmp.height * scale
        val outRect = RectF(
            dst.centerX() - drawW / 2f,
            dst.centerY() - drawH / 2f,
            dst.centerX() + drawW / 2f,
            dst.centerY() + drawH / 2f
        )
        canvas.drawBitmap(bmp, Rect(0, 0, bmp.width, bmp.height), outRect, paint)
    }

    private fun clipText(text: String, paint: Paint, maxW: Float): String {
        if (maxW <= 0f || paint.measureText(text) <= maxW) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxW) end--
        return text.substring(0, end) + "…"
    }

    /**
     * Mantiene la firma pública de utilidad para crear un logo escalado preservando proporción.
     */
    fun scaleWithoutExceedingLimit(bmp: Bitmap, targetMaxSide: Int): Bitmap {
        val srcMax = max(bmp.width, bmp.height).coerceAtLeast(1)
        val scale = (targetMaxSide.toFloat() / srcMax.toFloat()).coerceAtMost(MAX_BRANDING_UPSCALE_FACTOR)
        if (abs(scale - 1f) < 0.01f) return bmp
        val m = Matrix().apply { setScale(scale, scale) }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    }
}
