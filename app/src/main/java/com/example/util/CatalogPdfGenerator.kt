package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.MM_PER_INCH
import com.example.data.model.POSTER_HEADLINE_DEFAULT
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.QrPosterLayoutMetrics
import com.example.data.model.QrPosterOrientation
import com.example.data.model.QrPosterStyle
import com.example.data.model.BrandingMode
import com.example.data.model.BrandingPlacementRect
import com.example.data.model.LogoShape
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.StoreMember
import com.example.data.model.StoreQrPosterSettings
import com.example.data.model.StoreSummary
import com.example.data.model.computePlacementRectFromPercent
import com.example.data.model.buildWhatsappChatQrUrl
import com.example.data.model.computeQrPosterLayout
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object CatalogPdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 points (72 dpi)
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 36f
    private const val MARGIN_TOP = 36f
    private const val MARGIN_BOTTOM = 42f
    private const val ROW_HEIGHT = 68f
    private const val ROW_GAP = 8f
    private const val THUMB_SIZE = 50f

    /**
     * Genera un PDF multi-página con los productos visibles del catálogo.
     * Solo incluye nombre, categoría, foto (si está accesible), precio de venta,
     * cantidad de stock y disponibilidad; nunca costo, ganancia ni valor del stock.
     */
    fun generateCatalogPdf(
        context: Context,
        snapshot: PublicCatalogSnapshot,
        seller: StoreMember? = null,
        kazitaBrandHidden: Boolean = false,
        brandingConfig: StoreBrandingConfig? = null,
        storeLogoUri: String = "",
        storePrimaryColor: Int = Color.parseColor("#064E3B"),
        storeAccentColor: Int = Color.parseColor("#F59E0B")
    ): File {
        val outDir = File(context.cacheDir, "catalog_pdfs").apply { mkdirs() }
        val safeCode = snapshot.storeCode
            .uppercase()
            .filter { it.isLetterOrDigit() || it == '-' }
            .ifBlank { "KAZITA" }
        val outFile = File(outDir, "catalogo_${safeCode}.pdf")

        // Pre-descarga o decodifica miniaturas de forma segura (sin bloquear demasiado tiempo)
        val thumbCache = hashMapOf<String, Bitmap?>()
        snapshot.items.forEach { item ->
            val url = item.photoUrl.trim()
            if (url.isNotBlank() && !thumbCache.containsKey(url)) {
                thumbCache[url] = loadThumbnailSafely(context, url, 112)
            }
        }
        val activeBranding = brandingConfig?.takeIf { it.applyToPdfCatalog && it.mode != BrandingMode.NONE }
        var processedLogoBmp: Bitmap? = null
        var logoAvgLum = 0.5
        if (activeBranding != null) {
            val resolvedUri = activeBranding.resolveWatermarkLogoUri(storeLogoUri)
            val rawPair = if (resolvedUri.isNotBlank()) {
                LogoBrandingProcessor.loadRawLogoSafely(context, resolvedUri, maxSidePx = 256)
            } else null
            if (rawPair != null) {
                val processed = LogoBrandingProcessor.processLogoBitmap(rawPair.first, rawPair.second, activeBranding)
                if (processed.bitmap !== rawPair.first && !rawPair.first.isRecycled) runCatching { rawPair.first.recycle() }
                processedLogoBmp = processed.bitmap
                logoAvgLum = processed.avgLuminance
            }
        }

        val headerHeightFirstPage = 88f
        val headerHeightNextPage = 44f
        val usableFirst = PAGE_HEIGHT - MARGIN_TOP - headerHeightFirstPage - MARGIN_BOTTOM
        val usableNext = PAGE_HEIGHT - MARGIN_TOP - headerHeightNextPage - MARGIN_BOTTOM
        val step = ROW_HEIGHT + ROW_GAP
        val perFirst = (usableFirst / step).toInt().coerceAtLeast(1)
        val perNext = (usableNext / step).toInt().coerceAtLeast(1)

        val totalItems = snapshot.items.size
        val totalPages = if (totalItems <= perFirst) {
            1
        } else {
            1 + ((totalItems - perFirst + perNext - 1) / perNext)
        }

        val bgCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            style = Paint.Style.FILL
        }
        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D1FAE5")
            textSize = 10.5f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10f
        }
        val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val stockOkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#047857")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val stockLowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D97706")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val stockOutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B91C1C")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val thumbPlaceholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.FILL
        }
        val thumbLetterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
        }

        val updatedText = if (snapshot.updatedAtMs > 0L) {
            "Actualizado: ${formatDateTimeShort(snapshot.updatedAtMs)}"
        } else {
            "Actualizado: ${formatDateTimeShort(System.currentTimeMillis())}"
        }

        val pdfDocument = PdfDocument()
        try {
            var itemIndex = 0
            for (pageNum in 1..totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                val contentWidth = PAGE_WIDTH - (MARGIN_H * 2)

                var cursorY = MARGIN_TOP
                if (pageNum == 1) {
                    val headerRect = RectF(MARGIN_H, cursorY, PAGE_WIDTH - MARGIN_H, cursorY + 72f)
                    canvas.drawRoundRect(headerRect, 12f, 12f, headerBgPaint)
                    canvas.drawText(
                        ellipsizeText(snapshot.name.ifBlank { "Catálogo" }, headerTitlePaint, contentWidth - 28f),
                        MARGIN_H + 14f,
                        cursorY + 28f,
                        headerTitlePaint
                    )
                    val sellerPart = seller?.let {
                        context.getString(
                            R.string.catalog_pdf_attendant_header,
                            extractAttendantFirstName(it.name, context.getString(R.string.catalog_attendant_fallback_name))
                        )
                    }.orEmpty()
                    canvas.drawText(
                        ellipsizeText("$updatedText • Código: $safeCode$sellerPart", headerSubPaint, contentWidth - 28f),
                        MARGIN_H + 14f,
                        cursorY + 48f,
                        headerSubPaint
                    )
                    canvas.drawText(
                        "${snapshot.items.size} producto(s) disponibles en el catálogo",
                        MARGIN_H + 14f,
                        cursorY + 62f,
                        headerSubPaint
                    )
                    cursorY += headerHeightFirstPage
                } else {
                    canvas.drawText(
                        "${snapshot.name.ifBlank { "Catálogo" }} ($safeCode) • $updatedText",
                        MARGIN_H,
                        cursorY + 18f,
                        metaPaint
                    )
                    cursorY += headerHeightNextPage
                }

                if (snapshot.items.isEmpty()) {
                    canvas.drawText(
                        "No hay productos visibles para mostrar en el catálogo.",
                        MARGIN_H,
                        cursorY + 24f,
                        metaPaint
                    )
                } else {
                    val countForPage = if (pageNum == 1) perFirst else perNext
                    val endIdx = (itemIndex + countForPage).coerceAtMost(totalItems)
                    while (itemIndex < endIdx) {
                        val item = snapshot.items[itemIndex]
                        drawProductRow(
                            canvas = canvas,
                            item = item,
                            topY = cursorY,
                            contentWidth = contentWidth,
                            thumbBitmap = thumbCache[item.photoUrl.trim()],
                            bgCardPaint = bgCardPaint,
                            borderPaint = borderPaint,
                            titlePaint = titlePaint,
                            metaPaint = metaPaint,
                            pricePaint = pricePaint,
                            stockPaint = when {
                                item.stock <= 0 -> stockOutPaint
                                item.isLowStock -> stockLowPaint
                                else -> stockOkPaint
                            },
                            thumbPlaceholderPaint = thumbPlaceholderPaint,
                            thumbLetterPaint = thumbLetterPaint,
                            brandingConfig = activeBranding,
                            brandingLogo = processedLogoBmp,
                            brandingLogoAvgLum = logoAvgLum,
                            storeName = snapshot.name,
                            storePrimaryColor = storePrimaryColor,
                            storeAccentColor = storeAccentColor
                        )
                        cursorY += step
                        itemIndex++
                    }
                }

                canvas.drawText(
                    "Página $pageNum de $totalPages",
                    MARGIN_H,
                    PAGE_HEIGHT - 18f,
                    footerPaint
                )
                if (!kazitaBrandHidden) {
                    val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(204, 15, 23, 42)
                        textSize = 9.5f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.RIGHT
                    }
                    canvas.drawText(
                        context.getString(R.string.made_with_kazita_stamp),
                        PAGE_WIDTH - MARGIN_H,
                        PAGE_HEIGHT - 18f,
                        stampPaint
                    )
                }
                pdfDocument.finishPage(page)
            }

            FileOutputStream(outFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
        } finally {
            pdfDocument.close()
            thumbCache.values.forEach { bmp ->
                if (bmp != null && !bmp.isRecycled) {
                    bmp.recycle()
                }
            }
            if (processedLogoBmp != null && !processedLogoBmp.isRecycled) {
                runCatching { processedLogoBmp.recycle() }
            }
        }
        return outFile
    }

    fun shareCatalogPdf(
        context: Context,
        pdfFile: File,
        storeName: String,
        shareMessage: String = ""
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val cleanText = shareMessage.ifBlank {
            context.getString(R.string.catalog_pdf_share_subject, storeName)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.catalog_pdf_share_subject, storeName))
            putExtra(Intent.EXTRA_TEXT, cleanText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.catalog_pdf_share_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun drawProductRow(
        canvas: Canvas,
        item: PublicCatalogSnapshotItem,
        topY: Float,
        contentWidth: Float,
        thumbBitmap: Bitmap?,
        bgCardPaint: Paint,
        borderPaint: Paint,
        titlePaint: Paint,
        metaPaint: Paint,
        pricePaint: Paint,
        stockPaint: Paint,
        thumbPlaceholderPaint: Paint,
        thumbLetterPaint: Paint,
        brandingConfig: StoreBrandingConfig? = null,
        brandingLogo: Bitmap? = null,
        brandingLogoAvgLum: Double = 0.5,
        storeName: String = "",
        storePrimaryColor: Int = Color.parseColor("#064E3B"),
        storeAccentColor: Int = Color.parseColor("#F59E0B")
    ) {
        val rightX = MARGIN_H + contentWidth
        val cardRect = RectF(MARGIN_H, topY, rightX, topY + ROW_HEIGHT)
        canvas.drawRoundRect(cardRect, 10f, 10f, bgCardPaint)
        canvas.drawRoundRect(cardRect, 10f, 10f, borderPaint)

        val thumbLeft = MARGIN_H + 10f
        val thumbTop = topY + (ROW_HEIGHT - THUMB_SIZE) / 2f
        val thumbRect = RectF(thumbLeft, thumbTop, thumbLeft + THUMB_SIZE, thumbTop + THUMB_SIZE)
        if (thumbBitmap != null && !thumbBitmap.isRecycled) {
            val src = Rect(0, 0, thumbBitmap.width, thumbBitmap.height)
            canvas.drawBitmap(thumbBitmap, src, thumbRect, null)
            if (brandingConfig != null) {
                val wmW = (thumbRect.width() * (brandingConfig.sizePercent / 100f)).coerceIn(10f, thumbRect.width() * 0.45f)
                val wmH = if (brandingConfig.shape == LogoShape.CIRCLE || brandingConfig.shape == LogoShape.ROUNDED_SQUARE || brandingConfig.shape == LogoShape.HEXAGON) {
                    wmW
                } else (wmW * 0.72f).coerceAtLeast(8f)
                val desired = computePlacementRectFromPercent(
                    container = BrandingPlacementRect(thumbRect.left, thumbRect.top, thumbRect.right, thumbRect.bottom),
                    posXPercent = brandingConfig.posXPercent,
                    posYPercent = brandingConfig.posYPercent,
                    widthPx = wmW,
                    heightPx = wmH,
                    edgePad = 2f
                )
                val wmRect = RectF(desired.left, desired.top, desired.right, desired.bottom)
                val zoneLum = LogoBrandingProcessor.calculateBitmapLuminance(thumbBitmap)
                LogoBrandingProcessor.drawBrandedMark(
                    canvas = canvas,
                    rect = wmRect,
                    config = brandingConfig,
                    logoBitmap = brandingLogo,
                    storeName = storeName,
                    storePrimaryColor = storePrimaryColor,
                    storeAccentColor = storeAccentColor,
                    zoneLuminance = zoneLum,
                    logoAvgLuminance = brandingLogoAvgLum
                )
            }
        } else {
            canvas.drawRoundRect(thumbRect, 8f, 8f, thumbPlaceholderPaint)
            val initial = item.name.trim().firstOrNull()?.uppercase() ?: "K"
            val baseline = thumbTop + THUMB_SIZE / 2f - ((thumbLetterPaint.descent() + thumbLetterPaint.ascent()) / 2f)
            canvas.drawText(initial, thumbLeft + THUMB_SIZE / 2f, baseline, thumbLetterPaint)
        }

        val textLeft = thumbLeft + THUMB_SIZE + 12f
        val textMaxWidth = (rightX - 115f) - textLeft
        canvas.drawText(
            ellipsizeText(item.name, titlePaint, textMaxWidth),
            textLeft,
            topY + 26f,
            titlePaint
        )
        canvas.drawText(
            ellipsizeText("Categoría: ${item.category.ifBlank { "General" }}", metaPaint, textMaxWidth),
            textLeft,
            topY + 44f,
            metaPaint
        )
        if (item.hasVariants && (item.variants.isNotEmpty() || item.variantAttributes.isNotEmpty())) {
            val varSummary = com.example.data.model.ProductVariantMath.formatCompactAttributesSummary(
                attributes = item.variantAttributes,
                variants = item.variants
            )
            if (varSummary.isNotBlank()) {
                canvas.drawText(
                    ellipsizeText(varSummary, metaPaint, textMaxWidth),
                    textLeft,
                    topY + 58f,
                    metaPaint
                )
            }
        }

        val priceRight = rightX - 12f
        canvas.drawText(formatCurrency(item.salePrice), priceRight, topY + 28f, pricePaint)
        canvas.drawText(
            "Stock: ${item.stock} u. • ${item.availabilityLabel()}",
            priceRight,
            topY + 48f,
            stockPaint
        )
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun loadThumbnailSafely(context: Context, photoUrl: String, targetSizePx: Int): Bitmap? {
        val maxThumbDim = targetSizePx.coerceAtMost(96)
        return CatalogPhotoProcessor.loadOrientedBitmap(
            context = context,
            source = photoUrl,
            maxDimPx = maxThumbDim,
            useCache = true
        )
    }
}

/**
 * Generador determinístico de carteles imprimibles con QR permanente para Kazita.
 * - Codifica exclusivamente la URL fija `{PUBLIC_BASE_URL}/c/{storeCode}` con ZXing core (EC level Q).
 * - El QR siempre se dibuja en negro (#000000) sobre fondo blanco (#FFFFFF) con zona de silencio.
 * - PDF con módulos vectoriales (`drawRect`), PNG a 300 dpi, e impresión vía `PrintManager`.
 */
object CatalogQrPosterGenerator {

    const val DEFAULT_QUIET_MODULES = 4

    /**
     * Genera la matriz booleana exacta de módulos QR de forma 100% determinística.
     * La misma URL siempre produce idéntica matriz y tamaño.
     */
    fun encodeDeterministicQrMatrix(content: String): Array<BooleanArray> {
        val clean = content.trim()
        require(clean.isNotEmpty()) { "La URL del QR no puede estar vacía." }
        val hints = mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        val qrCode = Encoder.encode(clean, ErrorCorrectionLevel.Q, hints)
        val byteMatrix = qrCode.matrix ?: error("ZXing no devolvió matriz QR.")
        val width = byteMatrix.width
        val height = byteMatrix.height
        return Array(height) { y ->
            BooleanArray(width) { x ->
                byteMatrix.get(x, y).toInt() != 0
            }
        }
    }

    /**
     * Renderiza un QR nítido en negro puro sobre blanco puro con zona de silencio.
     */
    fun renderQrBitmap(
        content: String,
        sizePx: Int,
        quietModules: Int = DEFAULT_QUIET_MODULES
    ): Bitmap {
        val matrix = encodeDeterministicQrMatrix(content)
        val modules = matrix.size
        val totalModules = modules + quietModules * 2
        val target = sizePx.coerceAtLeast(totalModules * 2)
        val bitmap = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(target * target) { Color.WHITE }
        val scale = target.toDouble() / totalModules.toDouble()
        for (row in 0 until modules) {
            val yStart = ((row + quietModules) * scale).toInt().coerceIn(0, target)
            val yEnd = ((row + quietModules + 1) * scale).toInt().coerceIn(yStart, target)
            for (col in 0 until modules) {
                if (matrix[row][col]) {
                    val xStart = ((col + quietModules) * scale).toInt().coerceIn(0, target)
                    val xEnd = ((col + quietModules + 1) * scale).toInt().coerceIn(xStart, target)
                    for (py in yStart until yEnd) {
                        val rowOffset = py * target
                        for (px in xStart until xEnd) {
                            pixels[rowOffset + px] = Color.BLACK
                        }
                    }
                }
            }
        }
        bitmap.setPixels(pixels, 0, target, 0, 0, target, target)
        return bitmap
    }

    /**
     * Dibuja un QR vectorial (rectángulos negros exactos sobre fondo blanco con zona de silencio).
     * Garantiza contraste máximo incluso en el estilo OSCURO.
     */
    fun drawQrVector(
        canvas: Canvas,
        matrix: Array<BooleanArray>,
        rect: RectF,
        quietModules: Int = DEFAULT_QUIET_MODULES,
        cornerRadiusPx: Float = 0f
    ) {
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val blackPaint = Paint(Paint.ANTI_ALIAS_FLAG.inv() and 0).apply {
            color = Color.BLACK
            style = Paint.Style.FILL
            isAntiAlias = false
        }
        if (cornerRadiusPx > 0f) {
            canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, whitePaint)
        } else {
            canvas.drawRect(rect, whitePaint)
        }
        val modules = matrix.size
        if (modules == 0) return
        val totalModules = (modules + quietModules * 2).toFloat()
        val side = minOf(rect.width(), rect.height())
        val offsetX = rect.left + (rect.width() - side) / 2f
        val offsetY = rect.top + (rect.height() - side) / 2f
        val cell = side / totalModules
        // Pequeña superposición subpíxel para evitar rendijas anti-alias entre módulos en PDF/impresora
        val overlap = (cell * 0.02f).coerceAtMost(0.25f)
        for (row in 0 until modules) {
            val top = offsetY + (row + quietModules) * cell
            val bottom = top + cell + overlap
            for (col in 0 until modules) {
                if (matrix[row][col]) {
                    val left = offsetX + (col + quietModules) * cell
                    val right = left + cell + overlap
                    canvas.drawRect(left, top, right, bottom, blackPaint)
                }
            }
        }
    }

    fun loadStoreLogoSafely(context: Context, logoUri: String, targetSizePx: Int = 512): Bitmap? {
        val clean = logoUri.trim()
        if (clean.isBlank()) return null
        return runCatching {
            val bytes: ByteArray? = when {
                clean.startsWith("http://", ignoreCase = true) ||
                    clean.startsWith("https://", ignoreCase = true) -> {
                    val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 3500
                        readTimeout = 3500
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode in 200..299) conn.inputStream.use { it.readBytes() } else null
                    } finally {
                        conn.disconnect()
                    }
                }
                clean.startsWith("content://", ignoreCase = true) ||
                    clean.startsWith("file://", ignoreCase = true) -> {
                    context.contentResolver.openInputStream(Uri.parse(clean))?.use { it.readBytes() }
                }
                clean.startsWith("/") -> {
                    val f = File(clean)
                    if (f.exists()) f.readBytes() else null
                }
                else -> null
            }
            val data = bytes ?: return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(data, 0, data.size, opts)
            var inSample = 1
            val maxDim = maxOf(opts.outWidth, opts.outHeight)
            while (maxDim / inSample > targetSizePx * 2) {
                inSample *= 2
            }
            val decoded = BitmapFactory.decodeByteArray(
                data,
                0,
                data.size,
                BitmapFactory.Options().apply { inSampleSize = inSample }
            ) ?: return null
            val scale = targetSizePx.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1)
            if (scale >= 1f) decoded else {
                val w = (decoded.width * scale).toInt().coerceAtLeast(1)
                val h = (decoded.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, w, h, true).also {
                    if (it !== decoded && !decoded.isRecycled) decoded.recycle()
                }
            }
        }.getOrNull()
    }

    private fun toOpaqueColor(argbLong: Long, fallback: Int): Int {
        return runCatching {
            val rgb = (argbLong and 0x00FFFFFFL).toInt()
            Color.rgb((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF)
        }.getOrDefault(fallback)
    }

    private fun luminanceOf(color: Int): Double {
        val r = Color.red(color) / 255.0
        val g = Color.green(color) / 255.0
        val b = Color.blue(color) / 255.0
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun blendColor(a: Int, b: Int, ratioB: Float): Int {
        val inv = 1f - ratioB
        return Color.rgb(
            (Color.red(a) * inv + Color.red(b) * ratioB).toInt().coerceIn(0, 255),
            (Color.green(a) * inv + Color.green(b) * ratioB).toInt().coerceIn(0, 255),
            (Color.blue(a) * inv + Color.blue(b) * ratioB).toInt().coerceIn(0, 255)
        )
    }

    private fun drawCenteredLines(
        canvas: Canvas,
        text: String,
        centerX: Float,
        startY: Float,
        maxWidth: Float,
        maxLines: Int,
        paint: Paint,
        lineHeightFactor: Float = 1.22f
    ): Float {
        val paragraphs = text.replace("\r", "").split("\n").map { it.trim() }.filter { it.isNotBlank() }
        val lines = mutableListOf<String>()
        for (para in paragraphs) {
            if (lines.size >= maxLines) break
            val words = para.split(Regex("\\s+")).filter { it.isNotBlank() }
            var current = ""
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = candidate
                } else {
                    if (current.isNotEmpty()) {
                        lines += current
                        if (lines.size >= maxLines) {
                            current = ""
                            break
                        }
                    }
                    current = ellipsizeText(word, paint, maxWidth)
                }
            }
            if (current.isNotEmpty() && lines.size < maxLines) {
                lines += current
            }
        }
        val prevAlign = paint.textAlign
        paint.textAlign = Paint.Align.CENTER
        val lineStep = paint.textSize * lineHeightFactor
        var y = startY
        lines.forEachIndexed { idx, rawLine ->
            val line = if (idx == maxLines - 1) ellipsizeText(rawLine, paint, maxWidth) else rawLine
            canvas.drawText(line, centerX, y, paint)
            if (idx < lines.lastIndex) y += lineStep
        }
        paint.textAlign = prevAlign
        return y
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun drawPosterLogo(
        canvas: Canvas,
        storeName: String,
        logoBitmap: Bitmap?,
        cx: Float,
        cy: Float,
        sizePx: Float,
        primaryColor: Int,
        borderColor: Int
    ) {
        val radius = sizePx / 2f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = (sizePx * 0.035f).coerceAtLeast(1.2f)
        }
        canvas.drawCircle(cx, cy, radius, bgPaint)
        if (logoBitmap != null && !logoBitmap.isRecycled) {
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius * 0.94f, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            val srcW = logoBitmap.width.toFloat()
            val srcH = logoBitmap.height.toFloat()
            val dstSize = sizePx * 0.94f
            val scale = maxOf(dstSize / srcW, dstSize / srcH)
            val drawW = srcW * scale
            val drawH = srcH * scale
            val dstRect = RectF(cx - drawW / 2f, cy - drawH / 2f, cx + drawW / 2f, cy + drawH / 2f)
            canvas.drawBitmap(logoBitmap, null, dstRect, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
            canvas.restore()
        } else {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primaryColor
                style = Paint.Style.FILL
            }
            canvas.drawCircle(cx, cy, radius * 0.9f, fillPaint)
            val initial = storeName.trim().firstOrNull()?.uppercase() ?: "K"
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (luminanceOf(primaryColor) > 0.55) Color.parseColor("#0F172A") else Color.WHITE
                textSize = sizePx * 0.46f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(initial, cx, baseline, textPaint)
        }
        canvas.drawCircle(cx, cy, radius, borderPaint)
    }

    /**
     * Dibuja el cartel completo en el `Canvas` provisto (PDF vectorial o Bitmap 300 dpi).
     */
    fun drawPosterOnCanvas(
        canvas: Canvas,
        widthPx: Float,
        heightPx: Float,
        store: StoreSummary,
        logoBitmap: Bitmap?,
        settings: StoreQrPosterSettings,
        catalogUrl: String,
        whatsappQrUrl: String = buildWhatsappChatQrUrl(settings.whatsappPhone),
        madeWithKazitaLabel: String = "Hecho con Kazita",
        whatsappQrCaption: String = "Escribinos por WhatsApp",
        stableLegend: String = "Este QR no cambia aunque actualices el catálogo"
    ) {
        val cleanSettings = settings.sanitized(store.id)
        val hasWaQr = cleanSettings.showWhatsappQr && whatsappQrUrl.isNotBlank()
        val layout = computeQrPosterLayout(
            format = cleanSettings.format,
            orientation = cleanSettings.orientation,
            hasWhatsappQr = hasWaQr
        )
        val pxPerMmX = widthPx / layout.pageWidthMm.toFloat()
        val pxPerMmY = heightPx / layout.pageHeightMm.toFloat()
        val pxPerMm = minOf(pxPerMmX, pxPerMmY)
        val marginPx = layout.marginMm.toFloat() * pxPerMm

        val primaryColor = toOpaqueColor(store.primaryColorHex, Color.parseColor("#064E3B"))
        val accentColor = toOpaqueColor(store.accentColorHex, Color.parseColor("#10B981"))
        val storeName = store.name.trim().ifBlank { "Mi Tienda" }
        val headline = cleanSettings.headline.ifBlank { POSTER_HEADLINE_DEFAULT }

        val isDark = cleanSettings.style == QrPosterStyle.OSCURO
        val isModern = cleanSettings.style == QrPosterStyle.MODERNO

        val bgColor = when (cleanSettings.style) {
            QrPosterStyle.CLASICO -> Color.WHITE
            QrPosterStyle.MODERNO -> blendColor(Color.WHITE, primaryColor, 0.06f)
            QrPosterStyle.OSCURO -> blendColor(Color.parseColor("#0B1120"), primaryColor, 0.22f)
        }
        val titleColor = if (isDark) Color.WHITE else Color.parseColor("#0F172A")
        val bodyColor = if (isDark) Color.parseColor("#E2E8F0") else Color.parseColor("#334155")
        val subtleColor = if (isDark) Color.parseColor("#CBD5E1") else Color.parseColor("#475569")
        val accentOnBg = if (isDark) {
            if (luminanceOf(accentColor) < 0.35) Color.parseColor("#6EE7B7") else accentColor
        } else {
            if (luminanceOf(primaryColor) > 0.72) Color.parseColor("#0F172A") else primaryColor
        }

        // Fondo de página
        canvas.drawColor(bgColor)

        val safeLeft = marginPx
        val safeTop = marginPx
        val safeRight = widthPx - marginPx
        val safeBottom = heightPx - marginPx
        val safeW = safeRight - safeLeft
        val safeH = safeBottom - safeTop

        // Marco o decoración según estilo
        when (cleanSettings.style) {
            QrPosterStyle.CLASICO -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primaryColor
                    style = Paint.Style.STROKE
                    strokeWidth = 0.8f * pxPerMm
                }
                val innerFrame = RectF(safeLeft, safeTop, safeRight, safeBottom)
                canvas.drawRoundRect(innerFrame, 5f * pxPerMm, 5f * pxPerMm, framePaint)

                val topBand = RectF(safeLeft, safeTop, safeRight, safeTop + 5f * pxPerMm)
                val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primaryColor
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(topBand, 5f * pxPerMm, 5f * pxPerMm, bandPaint)
                canvas.drawRect(safeLeft, safeTop + 2.5f * pxPerMm, safeRight, safeTop + 5f * pxPerMm, bandPaint)
            }
            QrPosterStyle.MODERNO -> {
                val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    style = Paint.Style.FILL
                }
                val cardRect = RectF(safeLeft, safeTop, safeRight, safeBottom)
                canvas.drawRoundRect(cardRect, 7f * pxPerMm, 7f * pxPerMm, cardPaint)
                val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(
                    RectF(safeLeft + 8f * pxPerMm, safeTop, safeRight - 8f * pxPerMm, safeTop + 3.2f * pxPerMm),
                    1.6f * pxPerMm,
                    1.6f * pxPerMm,
                    accentBar
                )
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = blendColor(primaryColor, Color.WHITE, 0.7f)
                    style = Paint.Style.STROKE
                    strokeWidth = 0.5f * pxPerMm
                }
                canvas.drawRoundRect(cardRect, 7f * pxPerMm, 7f * pxPerMm, strokePaint)
            }
            QrPosterStyle.OSCURO -> {
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = blendColor(accentColor, Color.WHITE, 0.15f)
                    style = Paint.Style.STROKE
                    strokeWidth = 0.7f * pxPerMm
                }
                canvas.drawRoundRect(
                    RectF(safeLeft, safeTop, safeRight, safeBottom),
                    6f * pxPerMm,
                    6f * pxPerMm,
                    borderPaint
                )
            }
        }

        val innerPad = 6f * pxPerMm
        val cLeft = safeLeft + innerPad
        val cRight = safeRight - innerPad
        val cTop = safeTop + innerPad + if (cleanSettings.style == QrPosterStyle.CLASICO) 3f * pxPerMm else 1.5f * pxPerMm
        val cBottom = safeBottom - innerPad
        val cW = cRight - cLeft
        val cH = cBottom - cTop

        val mainMatrix = encodeDeterministicQrMatrix(catalogUrl)
        val waMatrix = if (hasWaQr) encodeDeterministicQrMatrix(whatsappQrUrl) else null
        val displayUrl = catalogUrl.removePrefix("https://").removePrefix("http://")
        val showWaText = cleanSettings.showWhatsapp && cleanSettings.whatsappPhone.length >= 8
        val waDisplay = if (showWaText) "WhatsApp: +${cleanSettings.whatsappPhone}" else ""

        // Footer fijo (sello + leyenda QR estable)
        val stampH = if (!store.kazitaBrandHidden) 5.5f * pxPerMm else 0f
        val legendH = 5.0f * pxPerMm
        val footerTop = cBottom - stampH - legendH
        val bodyBottom = footerTop - 3f * pxPerMm

        val mainQrPx = layout.mainQrSizeMm.toFloat() * pxPerMm
        val waQrPx = layout.whatsappQrSizeMm.toFloat() * pxPerMm
        val logoPx = layout.logoSizeMm.toFloat() * pxPerMm

        if (cleanSettings.orientation == QrPosterOrientation.VERTICAL) {
            val centerX = (cLeft + cRight) / 2f
            val storeNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = titleColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 11.5f else 8.8f) * pxPerMm
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentOnBg
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 8.6f else 6.4f) * pxPerMm
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = titleColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 4.8f else 3.8f) * pxPerMm
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bodyColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 4.8f else 3.7f) * pxPerMm
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }

            // Bloque superior: logo + nombre + titular
            var y = cTop + logoPx / 2f + 1.5f * pxPerMm
            drawPosterLogo(canvas, storeName, logoBitmap, centerX, y, logoPx, primaryColor, accentOnBg)
            y += logoPx / 2f + storeNamePaint.textSize * 1.15f
            y = drawCenteredLines(canvas, storeName, centerX, y, cW, maxLines = 2, paint = storeNamePaint, lineHeightFactor = 1.1f)
            y += headlinePaint.textSize * 1.15f
            y = drawCenteredLines(canvas, headline, centerX, y, cW, maxLines = 2, paint = headlinePaint, lineHeightFactor = 1.15f)
            y += 4.5f * pxPerMm

            // Calcular espacio restante para QR y textos
            val maxQrFit = (bodyBottom - y - if (hasWaQr) waQrPx + 14f * pxPerMm else 22f * pxPerMm)
                .coerceAtLeast(layout.formatMinQrPx(pxPerMm))
            val actualMainQr = minOf(mainQrPx, cW * 0.92f, maxQrFit)
                .coerceAtLeast(layout.formatMinQrPx(pxPerMm))
            val qrLeft = centerX - actualMainQr / 2f
            val qrRect = RectF(qrLeft, y, qrLeft + actualMainQr, y + actualMainQr)
            val qrFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) Color.WHITE else blendColor(primaryColor, Color.WHITE, 0.78f)
                style = Paint.Style.STROKE
                strokeWidth = 0.6f * pxPerMm
            }
            if (isModern || isDark) {
                val qrBg = RectF(qrRect.left - 1.5f * pxPerMm, qrRect.top - 1.5f * pxPerMm, qrRect.right + 1.5f * pxPerMm, qrRect.bottom + 1.5f * pxPerMm)
                canvas.drawRoundRect(
                    qrBg,
                    3.5f * pxPerMm,
                    3.5f * pxPerMm,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
                )
                drawQrVector(canvas, mainMatrix, qrRect, DEFAULT_QUIET_MODULES, 0f)
            } else {
                drawQrVector(canvas, mainMatrix, qrRect, DEFAULT_QUIET_MODULES, 0f)
                canvas.drawRect(qrRect, qrFramePaint)
            }
            y = qrRect.bottom + 5.2f * pxPerMm

            // URL escrita debajo del QR
            canvas.drawText(ellipsizeText(displayUrl, urlPaint, cW), centerX, y, urlPaint)
            y += 4.8f * pxPerMm

            // Texto opcional: WhatsApp y nota libre de hasta 2 líneas
            if (showWaText && !hasWaQr) {
                val waPaint = Paint(infoPaint).apply {
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    color = accentOnBg
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(ellipsizeText(waDisplay, waPaint, cW), centerX, y + 1.2f * pxPerMm, waPaint)
                y += 6.2f * pxPerMm
            }
            if (cleanSettings.customNote.isNotBlank()) {
                y += 1.5f * pxPerMm
                y = drawCenteredLines(canvas, cleanSettings.customNote, centerX, y + infoPaint.textSize * 0.5f, cW, maxLines = 2, paint = infoPaint)
                y += 4f * pxPerMm
            }

            // Segundo QR opcional (WhatsApp)
            if (hasWaQr && waMatrix != null) {
                val availWa = (bodyBottom - y - 2f * pxPerMm).coerceAtLeast(18f * pxPerMm)
                val finalWaSize = minOf(waQrPx, availWa)
                val blockW = finalWaSize + 54f * pxPerMm
                val blockLeft = (centerX - minOf(blockW, cW) / 2f).coerceAtLeast(cLeft)
                val waTop = (y + 2f * pxPerMm).coerceAtMost(bodyBottom - finalWaSize)
                val waRect = RectF(blockLeft, waTop, blockLeft + finalWaSize, waTop + finalWaSize)
                drawQrVector(canvas, waMatrix, waRect, DEFAULT_QUIET_MODULES, 0f)
                if (!isDark) {
                    canvas.drawRect(waRect, qrFramePaint)
                }
                val textX = waRect.right + 4f * pxPerMm
                val maxTextW = (cRight - textX).coerceAtLeast(10f * pxPerMm)
                val waCaptionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = titleColor
                    textSize = (if (cleanSettings.format.minQrMm >= 60.0) 5.2f else 4.0f) * pxPerMm
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val waNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentOnBg
                    textSize = (if (cleanSettings.format.minQrMm >= 60.0) 4.6f else 3.6f) * pxPerMm
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val midY = waRect.centerY()
                canvas.drawText(ellipsizeText(whatsappQrCaption, waCaptionPaint, maxTextW), textX, midY - 1.2f * pxPerMm, waCaptionPaint)
                if (showWaText) {
                    canvas.drawText(ellipsizeText("+${cleanSettings.whatsappPhone}", waNumPaint, maxTextW), textX, midY + 5.2f * pxPerMm, waNumPaint)
                }
            }
        } else {
            // HORIZONTAL: columna izquierda marca/titular/datos, columna derecha QR grande (+ WA QR abajo)
            val rightColW = maxOf(mainQrPx + 6f * pxPerMm, cW * 0.44f)
            val leftColW = cW - rightColW - 6f * pxPerMm
            val leftCx = cLeft + leftColW / 2f
            val rightCx = cRight - rightColW / 2f

            val storeNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = titleColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 10.5f else 7.6f) * pxPerMm
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentOnBg
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 7.6f else 5.6f) * pxPerMm
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bodyColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 4.8f else 3.7f) * pxPerMm
            }
            val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = titleColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 4.4f else 3.4f) * pxPerMm
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            // Columna izquierda
            val leftTop = cTop + (bodyBottom - cTop) * 0.08f
            var ly = leftTop + logoPx / 2f
            drawPosterLogo(canvas, storeName, logoBitmap, leftCx, ly, logoPx, primaryColor, accentOnBg)
            ly += logoPx / 2f + storeNamePaint.textSize * 1.18f
            ly = drawCenteredLines(canvas, storeName, leftCx, ly, leftColW, maxLines = 2, paint = storeNamePaint, lineHeightFactor = 1.1f)
            ly += headlinePaint.textSize * 1.25f
            ly = drawCenteredLines(canvas, headline, leftCx, ly, leftColW, maxLines = 3, paint = headlinePaint, lineHeightFactor = 1.16f)
            if (cleanSettings.customNote.isNotBlank()) {
                ly += 6f * pxPerMm
                ly = drawCenteredLines(canvas, cleanSettings.customNote, leftCx, ly, leftColW, maxLines = 2, paint = infoPaint)
            }
            if (showWaText && !hasWaQr) {
                val waPaint = Paint(infoPaint).apply {
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    color = accentOnBg
                    textAlign = Paint.Align.CENTER
                }
                ly += 7f * pxPerMm
                canvas.drawText(ellipsizeText(waDisplay, waPaint, leftColW), leftCx, ly, waPaint)
            }
            if (hasWaQr && waMatrix != null) {
                val finalWaSize = minOf(waQrPx, (bodyBottom - ly - 5f * pxPerMm).coerceAtLeast(22f * pxPerMm))
                val waLeft = leftCx - finalWaSize / 2f
                val waTop = (bodyBottom - finalWaSize - 4f * pxPerMm).coerceAtLeast(ly + 5f * pxPerMm)
                val waRect = RectF(waLeft, waTop, waLeft + finalWaSize, waTop + finalWaSize)
                drawQrVector(canvas, waMatrix, waRect, DEFAULT_QUIET_MODULES, 0f)
                val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = subtleColor
                    textSize = 3.2f * pxPerMm
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    ellipsizeText(if (showWaText) "+${cleanSettings.whatsappPhone}" else whatsappQrCaption, capPaint, leftColW),
                    leftCx,
                    waRect.bottom + 3.8f * pxPerMm,
                    capPaint
                )
            }

            // Columna derecha: QR principal + URL
            val qrMin = layout.formatMinQrPx(pxPerMm)
            val qrFit = minOf(mainQrPx, rightColW * 0.94f, (bodyBottom - cTop) - 14f * pxPerMm)
                .coerceAtLeast(qrMin)
            val qrTop = cTop + ((bodyBottom - cTop) - qrFit - 7f * pxPerMm) / 2f
            val qrRect = RectF(rightCx - qrFit / 2f, qrTop, rightCx + qrFit / 2f, qrTop + qrFit)
            if (isModern || isDark) {
                canvas.drawRoundRect(
                    RectF(qrRect.left - 1.5f * pxPerMm, qrRect.top - 1.5f * pxPerMm, qrRect.right + 1.5f * pxPerMm, qrRect.bottom + 1.5f * pxPerMm),
                    3.5f * pxPerMm,
                    3.5f * pxPerMm,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
                )
                drawQrVector(canvas, mainMatrix, qrRect, DEFAULT_QUIET_MODULES, 0f)
            } else {
                drawQrVector(canvas, mainMatrix, qrRect, DEFAULT_QUIET_MODULES, 0f)
                canvas.drawRect(
                    qrRect,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = blendColor(primaryColor, Color.WHITE, 0.7f)
                        style = Paint.Style.STROKE
                        strokeWidth = 0.6f * pxPerMm
                    }
                )
            }
            canvas.drawText(ellipsizeText(displayUrl, urlPaint, rightColW), rightCx, qrRect.bottom + 5.8f * pxPerMm, urlPaint)
        }

        // Pie de página: leyenda QR estable + sello "Hecho con Kazita" (respetando kazitaBrandHidden)
        val centerX = (cLeft + cRight) / 2f
        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subtleColor
            textSize = (if (cleanSettings.format.minQrMm >= 60.0) 3.4f else 2.8f) * pxPerMm
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(ellipsizeText(stableLegend, legendPaint, cW), centerX, footerTop + legendPaint.textSize, legendPaint)
        if (!store.kazitaBrandHidden) {
            val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = subtleColor
                textSize = (if (cleanSettings.format.minQrMm >= 60.0) 3.0f else 2.5f) * pxPerMm
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(madeWithKazitaLabel, centerX, cBottom - 0.8f * pxPerMm, stampPaint)
        }
    }

    private fun QrPosterLayoutMetrics.formatMinQrPx(pxPerMm: Float): Float {
        val minMm = if (pageWidthMm.coerceAtLeast(pageHeightMm) > 250.0) 60.0 else 40.0
        return (minMm * pxPerMm).toFloat()
    }

    /**
     * Genera el cartel como PDF vectorial (`PdfDocument`) con módulos QR en rectángulos.
     */
    fun generatePosterPdf(
        context: Context,
        store: StoreSummary,
        logoBitmap: Bitmap?,
        settings: StoreQrPosterSettings,
        catalogUrl: String
    ): File {
        val cleanSettings = settings.sanitized(store.id)
        val waUrl = buildWhatsappChatQrUrl(cleanSettings.whatsappPhone)
        val layout = computeQrPosterLayout(
            format = cleanSettings.format,
            orientation = cleanSettings.orientation,
            hasWhatsappQr = cleanSettings.showWhatsappQr && waUrl.isNotBlank()
        )
        val outDir = File(context.cacheDir, "qr_posters").apply { mkdirs() }
        val safeCode = store.effectiveStoreCode()
            .uppercase()
            .filter { it.isLetterOrDigit() || it == '-' }
            .ifBlank { "KAZITA" }
        val outFile = File(outDir, "cartel_qr_${safeCode}_${cleanSettings.format.name.lowercase()}.pdf")

        var wrotePdf = false
        try {
            val pdfDocument = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(layout.pageWidthPt, layout.pageHeightPt, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                drawPosterOnCanvas(
                    canvas = page.canvas,
                    widthPx = layout.pageWidthPt.toFloat(),
                    heightPx = layout.pageHeightPt.toFloat(),
                    store = store,
                    logoBitmap = logoBitmap,
                    settings = cleanSettings,
                    catalogUrl = catalogUrl,
                    whatsappQrUrl = waUrl,
                    madeWithKazitaLabel = context.getString(R.string.made_with_kazita_stamp),
                    whatsappQrCaption = context.getString(R.string.qr_poster_whatsapp_qr_caption),
                    stableLegend = context.getString(R.string.qr_poster_stable_legend)
                )
                pdfDocument.finishPage(page)
                FileOutputStream(outFile).use { fos ->
                    pdfDocument.writeTo(fos)
                }
                wrotePdf = true
            } finally {
                runCatching { pdfDocument.close() }
            }
        } catch (_: Throwable) {
            // Entornos JVM sin native libpdfium (e.g. Robolectric): escribe PDF 1.4 vectorial liviano.
        }
        if (!wrotePdf || !outFile.exists() || outFile.length() == 0L) {
            writeMinimalPosterPdfFallback(
                outFile = outFile,
                layout = layout,
                catalogUrl = catalogUrl
            )
        }
        return outFile
    }

    private fun writeMinimalPosterPdfFallback(
        outFile: File,
        layout: QrPosterLayoutMetrics,
        catalogUrl: String
    ) {
        val w = layout.pageWidthPt
        val h = layout.pageHeightPt
        val matrix = encodeDeterministicQrMatrix(catalogUrl)
        val totalModules = (matrix.size + DEFAULT_QUIET_MODULES * 2).toDouble()
        val qrPt = layout.mainQrSizeMm * 72.0 / MM_PER_INCH
        val cell = qrPt / totalModules
        val startX = (w - qrPt) / 2.0
        val startY = (h - qrPt) / 2.0
        val stream = buildString {
            append("1 1 1 rg ").append("%.2f %.2f %.2f %.2f re f\n".format(java.util.Locale.US, startX, startY, qrPt, qrPt))
            append("0 0 0 rg\n")
            for (row in matrix.indices) {
                for (col in matrix[row].indices) {
                    if (matrix[row][col]) {
                        val x = startX + (col + DEFAULT_QUIET_MODULES) * cell
                        val y = startY + qrPt - (row + DEFAULT_QUIET_MODULES + 1) * cell
                        append("%.2f %.2f %.2f %.2f re f\n".format(java.util.Locale.US, x, y, cell, cell))
                    }
                }
            }
        }
        val streamBytes = stream.toByteArray(Charsets.US_ASCII)
        val objs = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $w $h] /Contents 4 0 R >>\nendobj\n",
            "4 0 obj\n<< /Length ${streamBytes.size} >>\nstream\n${stream}endstream\nendobj\n"
        )
        val sb = StringBuilder("%PDF-1.4\n")
        val offsets = mutableListOf(0)
        objs.forEach {
            offsets += sb.length
            sb.append(it)
        }
        val xrefOffset = sb.length
        sb.append("xref\n0 ${objs.size + 1}\n")
        sb.append("0000000000 65535 f \n")
        offsets.drop(1).forEach { off ->
            sb.append("%010d 00000 n \n".format(java.util.Locale.US, off))
        }
        sb.append("trailer\n<< /Size ${objs.size + 1} /Root 1 0 R >>\nstartxref\n$xrefOffset\n%%EOF\n")
        outFile.writeBytes(sb.toString().toByteArray(Charsets.US_ASCII))
    }

    fun sharePosterPdf(
        context: Context,
        pdfFile: File,
        storeName: String
    ) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.qr_poster_pdf_subject, storeName))
            putExtra(Intent.EXTRA_TEXT, context.getString(R.string.qr_poster_pdf_subject, storeName))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.qr_poster_pdf_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Genera el cartel como PNG a 300 dpi exactos.
     */
    fun generatePosterPng300Dpi(
        context: Context,
        store: StoreSummary,
        logoBitmap: Bitmap?,
        settings: StoreQrPosterSettings,
        catalogUrl: String
    ): Bitmap {
        val cleanSettings = settings.sanitized(store.id)
        val waUrl = buildWhatsappChatQrUrl(cleanSettings.whatsappPhone)
        val layout = computeQrPosterLayout(
            format = cleanSettings.format,
            orientation = cleanSettings.orientation,
            hasWhatsappQr = cleanSettings.showWhatsappQr && waUrl.isNotBlank()
        )
        val bmp = Bitmap.createBitmap(layout.pageWidthPx300, layout.pageHeightPx300, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawPosterOnCanvas(
            canvas = canvas,
            widthPx = layout.pageWidthPx300.toFloat(),
            heightPx = layout.pageHeightPx300.toFloat(),
            store = store,
            logoBitmap = logoBitmap,
            settings = cleanSettings,
            catalogUrl = catalogUrl,
            whatsappQrUrl = waUrl,
            madeWithKazitaLabel = context.getString(R.string.made_with_kazita_stamp),
            whatsappQrCaption = context.getString(R.string.qr_poster_whatsapp_qr_caption),
            stableLegend = context.getString(R.string.qr_poster_stable_legend)
        )
        return bmp
    }

    /**
     * Guarda el PNG en la galería vía MediaStore (sin permisos en Android 10+).
     * En Android 9 o inferior, abre el selector de compartir para guardarlo sin permisos amplios.
     */
    fun savePosterPngToGallery(
        context: Context,
        bitmap: Bitmap,
        storeCode: String
    ): Result<Uri> {
        val safeCode = storeCode.uppercase().filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "KAZITA" }
        val fileName = "Kazita_Cartel_QR_${safeCode}_${System.currentTimeMillis()}.png"
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Kazita")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("No se pudo crear la imagen en la galería.")
                resolver.openOutputStream(uri)?.use { out ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        "Error al comprimir PNG."
                    }
                } ?: error("No se pudo abrir el archivo de salida.")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                val outDir = File(context.cacheDir, "qr_posters").apply { mkdirs() }
                val outFile = File(outDir, fileName)
                FileOutputStream(outFile).use { out ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        "Error al comprimir PNG."
                    }
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(share, context.getString(R.string.qr_poster_png_chooser)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                uri
            }
        }
    }

    /**
     * Lanza el diálogo nativo de impresión (`PrintManager`) con `PrintedPdfDocument` vectorial.
     */
    fun printPoster(
        context: Context,
        store: StoreSummary,
        logoBitmap: Bitmap?,
        settings: StoreQrPosterSettings,
        catalogUrl: String
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("Servicio de impresión no disponible.")
        val cleanSettings = settings.sanitized(store.id)
        val waUrl = buildWhatsappChatQrUrl(cleanSettings.whatsappPhone)
        val safeName = store.name.trim().ifBlank { "Kazita" }
        val jobName = context.getString(R.string.qr_poster_pdf_subject, safeName)
        val mediaSize = if (cleanSettings.format.minQrMm >= 60.0) {
            PrintAttributes.MediaSize.ISO_A4
        } else {
            PrintAttributes.MediaSize.ISO_A5
        }
        val orientedSize = if (cleanSettings.orientation == QrPosterOrientation.HORIZONTAL) {
            mediaSize.asLandscape()
        } else {
            mediaSize.asPortrait()
        }
        val attributes = PrintAttributes.Builder()
            .setMediaSize(orientedSize)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()

        val adapter = object : PrintDocumentAdapter() {
            private var pdfDoc: PrintedPdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                pdfDoc?.close()
                pdfDoc = PrintedPdfDocument(context, newAttributes)
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("cartel_qr_${store.effectiveStoreCode().lowercase()}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = pdfDoc ?: run {
                    callback.onWriteFailed("Documento de impresión no inicializado.")
                    return
                }
                val page = doc.startPage(0)
                if (cancellationSignal?.isCanceled == true) {
                    doc.close()
                    pdfDoc = null
                    callback.onWriteCancelled()
                    return
                }
                drawPosterOnCanvas(
                    canvas = page.canvas,
                    widthPx = page.canvas.width.toFloat(),
                    heightPx = page.canvas.height.toFloat(),
                    store = store,
                    logoBitmap = logoBitmap,
                    settings = cleanSettings,
                    catalogUrl = catalogUrl,
                    whatsappQrUrl = waUrl,
                    madeWithKazitaLabel = context.getString(R.string.made_with_kazita_stamp),
                    whatsappQrCaption = context.getString(R.string.qr_poster_whatsapp_qr_caption),
                    stableLegend = context.getString(R.string.qr_poster_stable_legend)
                )
                doc.finishPage(page)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    doc.close()
                    pdfDoc = null
                }
            }

            override fun onFinish() {
                pdfDoc?.close()
                pdfDoc = null
            }
        }
        printManager.print(jobName, adapter, attributes)
    }

    /**
     * Auxiliar de conversión de mm a px para vistas previas o validaciones.
     */
    fun mmToPx(mm: Double, dpi: Int): Double = mm * dpi / MM_PER_INCH
}
