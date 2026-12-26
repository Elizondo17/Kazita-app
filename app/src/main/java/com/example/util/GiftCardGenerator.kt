package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.GiftCardRecord
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.formatCurrency
import com.example.data.model.formatShortDate
import java.io.File
import java.io.FileOutputStream

/**
 * Genera la imagen PNG y el PDF de un vale de regalo con logo, monto, código,
 * vigencia y sello "Hecho con Kazita" para compartir por WhatsApp.
 */
object GiftCardGenerator {

    private const val CARD_W = 1080
    private const val CARD_H = 640

    fun renderGiftCardBitmap(
        context: Context,
        card: GiftCardRecord,
        storeName: String,
        storeLogoUri: String = "",
        storePrimaryColorHex: Int = Color.parseColor("#064E3B"),
        storeAccentColorHex: Int = Color.parseColor("#D97706"),
        kazitaBrandHidden: Boolean = false
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_W, CARD_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val primaryColor = if (storePrimaryColorHex == 0) Color.parseColor("#064E3B") else storePrimaryColorHex
        val accentColor = if (storeAccentColorHex == 0) Color.parseColor("#D97706") else storeAccentColorHex

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") }
        canvas.drawRect(0f, 0f, CARD_W.toFloat(), CARD_H.toFloat(), bgPaint)

        val outerRect = RectF(32f, 32f, CARD_W - 32f, CARD_H - 32f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
        canvas.drawRoundRect(outerRect, 36f, 36f, headerPaint)

        // Subtle inner white voucher card
        val innerRect = RectF(56f, 178f, CARD_W - 56f, CARD_H - 96f)
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(innerRect, 28f, 28f, innerPaint)

        // Accent top stripe inside card
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(RectF(56f, 178f, CARD_W - 56f, 192f), 14f, 14f, stripePaint)

        val cleanStore = storeName.trim().ifBlank { "Kazita" }
        var textStartX = 72f

        val logoBitmap = if (storeLogoUri.isNotBlank()) {
            LogoBrandingProcessor.loadRawLogoSafely(context, storeLogoUri, maxSidePx = 256)?.first
        } else null
        if (logoBitmap != null) {
            val logoRect = RectF(64f, 60f, 154f, 150f)
            val circleBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawOval(logoRect, circleBg)
            LogoBrandingProcessor.drawBrandedMark(
                canvas = canvas,
                rect = RectF(70f, 66f, 148f, 144f),
                config = StoreBrandingConfig(storeId = card.storeId),
                logoBitmap = logoBitmap,
                storeName = cleanStore,
                storePrimaryColor = primaryColor,
                storeAccentColor = accentColor,
                zoneLuminance = 0.95,
                logoAvgLuminance = 0.5
            )
            textStartX = 178f
            logoBitmap.recycle()
        }

        val storePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(cleanStore.take(28), textStartX, 108f, storePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText("VALE DE REGALO", textStartX, 146f, subtitlePaint)

        // Amount big center-left
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("MONTO DISPONIBLE", 96f, 250f, labelPaint)

        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 86f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(formatCurrency(card.balance.coerceAtLeast(0.0)), 96f, 342f, amountPaint)

        // Recipient / buyer
        val personPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 26f
        }
        var infoY = 398f
        if (card.recipientName.isNotBlank()) {
            canvas.drawText("Para: ${card.recipientName.trim().take(34)}", 96f, infoY, personPaint)
            infoY += 36f
        }
        if (card.buyerName.isNotBlank()) {
            canvas.drawText("De parte de: ${card.buyerName.trim().take(34)}", 96f, infoY, personPaint)
            infoY += 36f
        }

        // Code box bottom-right
        val codeBox = RectF(96f, 434f, CARD_W - 96f, 514f)
        val codeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        val codeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(codeBox, 18f, 18f, codeBg)
        canvas.drawRoundRect(codeBox, 18f, 18f, codeBorder)

        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 42f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        canvas.drawText(card.code.trim().uppercase(), 126f, 488f, codePaint)

        val expiryText = if (card.expiresAtMs > 0L) {
            "Vence: ${formatShortDate(card.expiresAtMs)}"
        } else {
            "Sin vencimiento"
        }
        val expiryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 24f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(expiryText, CARD_W - 126f, 483f, expiryPaint)

        if (!kazitaBrandHidden) {
            val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 22f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Hecho con Kazita", CARD_W / 2f, CARD_H - 52f, stampPaint)
        }
        return bitmap
    }

    fun generateGiftCardPngFile(
        context: Context,
        card: GiftCardRecord,
        storeName: String,
        storeLogoUri: String = "",
        storePrimaryColorHex: Int = Color.parseColor("#064E3B"),
        storeAccentColorHex: Int = Color.parseColor("#D97706"),
        kazitaBrandHidden: Boolean = false
    ): File {
        val outDir = File(context.cacheDir, "receipt_pdfs").apply { mkdirs() }
        val safeCode = card.code.filter { it.isLetterOrDigit() }.ifBlank { "VALE" }
        val outFile = File(outDir, "vale_$safeCode.png")
        val bmp = renderGiftCardBitmap(
            context, card, storeName, storeLogoUri, storePrimaryColorHex, storeAccentColorHex, kazitaBrandHidden
        )
        try {
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
        } finally {
            bmp.recycle()
        }
        return outFile
    }

    fun generateGiftCardPdfFile(
        context: Context,
        card: GiftCardRecord,
        storeName: String,
        storeLogoUri: String = "",
        storePrimaryColorHex: Int = Color.parseColor("#064E3B"),
        storeAccentColorHex: Int = Color.parseColor("#D97706"),
        kazitaBrandHidden: Boolean = false
    ): File {
        val outDir = File(context.cacheDir, "receipt_pdfs").apply { mkdirs() }
        val safeCode = card.code.filter { it.isLetterOrDigit() }.ifBlank { "VALE" }
        val outFile = File(outDir, "vale_$safeCode.pdf")
        val bmp = renderGiftCardBitmap(
            context, card, storeName, storeLogoUri, storePrimaryColorHex, storeAccentColorHex, kazitaBrandHidden
        )
        val doc = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(CARD_W, CARD_H, 1).create()
            val page = doc.startPage(pageInfo)
            page.canvas.drawBitmap(bmp, 0f, 0f, null)
            doc.finishPage(page)
            FileOutputStream(outFile).use { fos -> doc.writeTo(fos) }
        } finally {
            doc.close()
            bmp.recycle()
        }
        return outFile
    }

    fun shareFile(context: Context, file: File, mimeType: String, caption: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir vale de regalo"))
    }
}
