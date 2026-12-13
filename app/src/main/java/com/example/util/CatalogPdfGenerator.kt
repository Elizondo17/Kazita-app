package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.StoreMember
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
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
        kazitaBrandHidden: Boolean = false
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
                            thumbLetterPaint = thumbLetterPaint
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
        thumbLetterPaint: Paint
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
        return runCatching {
            val bytes: ByteArray? = when {
                photoUrl.startsWith("http://", ignoreCase = true) ||
                    photoUrl.startsWith("https://", ignoreCase = true) -> {
                    val conn = (URL(photoUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 2500
                        readTimeout = 2500
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode in 200..299) {
                            conn.inputStream.use { it.readBytes() }
                        } else {
                            null
                        }
                    } finally {
                        conn.disconnect()
                    }
                }
                photoUrl.startsWith("content://", ignoreCase = true) ||
                    photoUrl.startsWith("file://", ignoreCase = true) -> {
                    context.contentResolver.openInputStream(Uri.parse(photoUrl))?.use { it.readBytes() }
                }
                photoUrl.startsWith("/") -> {
                    val f = File(photoUrl)
                    if (f.exists()) f.readBytes() else null
                }
                else -> null
            }
            val data = bytes ?: return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(data, 0, data.size, opts)
            var inSample = 1
            val maxDim = maxOf(opts.outWidth, opts.outHeight)
            if (maxDim > targetSizePx) {
                while (maxDim / inSample > targetSizePx * 2) {
                    inSample *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
            val decoded = BitmapFactory.decodeByteArray(data, 0, data.size, decodeOpts) ?: return null
            val maxThumbDim = targetSizePx.coerceAtMost(96)
            if (decoded.width <= maxThumbDim && decoded.height <= maxThumbDim) {
                decoded
            } else {
                val scale = maxThumbDim.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
                val dstW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val dstH = (decoded.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(decoded, dstW, dstH, true)
                if (scaled !== decoded && !decoded.isRecycled) {
                    decoded.recycle()
                }
                scaled
            }
        }.getOrNull()
    }
}
