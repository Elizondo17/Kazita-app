package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.KazitaSale
import com.example.data.model.buildSaleReceiptWhatsappText
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import java.io.File
import java.io.FileOutputStream

object SaleReceiptGenerator {

    private const val PAGE_WIDTH = 420
    private const val MARGIN_H = 26f
    private const val MARGIN_V = 28f

    /**
     * Genera un comprobante PDF limpio (sin costos, ganancia, comisión ni etiquetas de rol).
     * Se guarda en cacheDir/receipt_pdfs/ para compartir mediante FileProvider sin pedir permisos.
     */
    fun generateReceiptPdf(
        context: Context,
        sale: KazitaSale,
        storeName: String,
        kazitaBrandHidden: Boolean = false
    ): File {
        val outDir = File(context.cacheDir, "receipt_pdfs").apply { mkdirs() }
        val shortCode = sale.shortReceiptCode()
        val safeFileSuffix = shortCode.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "COMPROBANTE" }
        val outFile = File(outDir, "comprobante_${safeFileSuffix}.pdf")

        val cleanStore = storeName.trim().ifBlank { "Kazita" }
        val attendantFirst = extractAttendantFirstName(
            sale.sellerName,
            fallback = context.getString(R.string.catalog_attendant_fallback_name)
        )
        val lines = sale.resolvedLineItems()
        val pendingBalance = sale.resolvedBalancePending()
        val paidAmount = sale.resolvedAmountPaid()

        val rowHeight = 28f
        val extraClientHeight = if (sale.clientName.isNotBlank()) 20f else 0f
        val extraDiscountHeight = if (sale.discountAmount > 0.01) 18f else 0f
        val extraPendingHeight = if (pendingBalance > 0.01) 42f else 0f
        val calculatedHeight = (306f + extraClientHeight + extraDiscountHeight + extraPendingHeight + (lines.size.coerceAtLeast(1) * rowHeight))
            .toInt()
            .coerceIn(390, 1420)

        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            style = Paint.Style.FILL
        }
        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D1FAE5")
            textSize = 10.5f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11f
        }
        val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val totalBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#ECFDF5")
            style = Paint.Style.FILL
        }
        val totalBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A7F3D0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45309")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
        }

        var wrotePdf = false
        try {
            val pdfDocument = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, calculatedHeight, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                val contentWidth = PAGE_WIDTH - (MARGIN_H * 2f)
                val rightX = PAGE_WIDTH - MARGIN_H

                var y = MARGIN_V
                val headerRect = RectF(MARGIN_H, y, rightX, y + 64f)
                canvas.drawRoundRect(headerRect, 10f, 10f, headerBgPaint)
                canvas.drawText(
                    ellipsizeText(cleanStore, headerTitlePaint, contentWidth - 24f),
                    MARGIN_H + 12f,
                    y + 26f,
                    headerTitlePaint
                )
                canvas.drawText(
                    "Comprobante $shortCode • ${formatDateTimeShort(sale.createdAtMs)}",
                    MARGIN_H + 12f,
                    y + 46f,
                    headerSubPaint
                )
                y += 82f

                if (sale.clientName.isNotBlank()) {
                    canvas.drawText(
                        ellipsizeText("Cliente: ${sale.clientName.trim()}", boldBodyPaint, contentWidth),
                        MARGIN_H,
                        y,
                        boldBodyPaint
                    )
                    y += 18f
                }

                canvas.drawText("Te atendió: $attendantFirst", MARGIN_H, y, labelPaint)
                y += 14f
                canvas.drawLine(MARGIN_H, y, rightX, y, dividerPaint)
                y += 18f

                // Encabezado de tabla
                canvas.drawText("Detalle", MARGIN_H, y, labelPaint)
                canvas.drawText("Subtotal", rightX, y, amountPaint)
                y += 10f
                canvas.drawLine(MARGIN_H, y, rightX, y, dividerPaint)
                y += 18f

                if (lines.isEmpty()) {
                    canvas.drawText(
                        ellipsizeText(sale.itemsSummary.ifBlank { "Compra en tienda" }, boldBodyPaint, contentWidth - 85f),
                        MARGIN_H,
                        y,
                        boldBodyPaint
                    )
                    canvas.drawText(formatCurrency(sale.totalAmount), rightX, y, amountPaint)
                    y += rowHeight
                } else {
                    lines.forEach { line ->
                        val nameText = "${line.quantity}x ${line.productName}"
                        canvas.drawText(
                            ellipsizeText(nameText, boldBodyPaint, contentWidth - 95f),
                            MARGIN_H,
                            y,
                            boldBodyPaint
                        )
                        val subtotalText = if (line.subtotal > 0.0) formatCurrency(line.subtotal) else "-"
                        canvas.drawText(subtotalText, rightX, y, amountPaint)
                        if (line.unitPrice > 0.0) {
                            canvas.drawText(
                                "${formatCurrency(line.unitPrice)} c/u",
                                MARGIN_H + 8f,
                                y + 12f,
                                labelPaint
                            )
                        }
                        y += rowHeight
                    }
                }

                y += 4f
                val discountExtraBox = if (sale.discountAmount > 0.01) 18f else 0f
                val boxHeight = (if (pendingBalance > 0.01) 82f else 54f) + discountExtraBox
                val totalRect = RectF(MARGIN_H, y, rightX, y + boxHeight)
                canvas.drawRoundRect(totalRect, 8f, 8f, totalBoxPaint)
                canvas.drawRoundRect(totalRect, 8f, 8f, totalBorderPaint)

                var innerY = y
                if (sale.discountAmount > 0.01) {
                    val codeLabel = sale.discountCode.trim().ifBlank { "PROMO" }
                    canvas.drawText("Descuento ($codeLabel)", MARGIN_H + 12f, innerY + 18f, labelPaint)
                    canvas.drawText("-${formatCurrency(sale.discountAmount)}", rightX - 12f, innerY + 18f, amountPaint)
                    innerY += 18f
                }

                canvas.drawText("TOTAL", MARGIN_H + 12f, innerY + 24f, boldBodyPaint)
                canvas.drawText(formatCurrency(sale.totalAmount), rightX - 12f, innerY + 25f, totalPaint)
                canvas.drawText(
                    "Forma de pago: ${sale.resolvedPaymentMethod().label}",
                    MARGIN_H + 12f,
                    innerY + 42f,
                    labelPaint
                )

                if (pendingBalance > 0.01) {
                    canvas.drawText(
                        "Pagado: ${formatCurrency(paidAmount)}",
                        MARGIN_H + 12f,
                        innerY + 62f,
                        bodyPaint
                    )
                    canvas.drawText(
                        "Saldo pendiente: ${formatCurrency(pendingBalance)}",
                        rightX - 12f,
                        innerY + 62f,
                        pendingPaint
                    )
                }

                y += boxHeight + 22f
                canvas.drawText("¡Gracias por tu compra en $cleanStore!", PAGE_WIDTH / 2f, y, footerPaint)
                if (!kazitaBrandHidden) {
                    val kazitaStampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(204, 15, 23, 42)
                        textSize = 8.5f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(
                        context.getString(R.string.made_with_kazita_stamp),
                        PAGE_WIDTH / 2f,
                        y + 15f,
                        kazitaStampPaint
                    )
                }

                pdfDocument.finishPage(page)
                FileOutputStream(outFile).use { fos ->
                    pdfDocument.writeTo(fos)
                }
                wrotePdf = true
            } finally {
                runCatching { pdfDocument.close() }
            }
        } catch (_: Throwable) {
            // Entornos JVM sin native libpdfium (e.g. Robolectric): usa generador PDF 1.4 liviano.
        }
        if (!wrotePdf || !outFile.exists() || outFile.length() == 0L) {
            writeMinimalPdfFallback(
                outFile = outFile,
                storeName = cleanStore,
                shortCode = shortCode,
                sale = sale,
                attendantFirst = attendantFirst,
                lines = lines,
                paidAmount = paidAmount,
                pendingBalance = pendingBalance,
                kazitaBrandHidden = kazitaBrandHidden,
                kazitaStampLabel = context.getString(R.string.made_with_kazita_stamp)
            )
        }
        return outFile
    }

    private fun writeMinimalPdfFallback(
        outFile: File,
        storeName: String,
        shortCode: String,
        sale: KazitaSale,
        attendantFirst: String,
        lines: List<com.example.data.model.SaleReceiptLine>,
        paidAmount: Double,
        pendingBalance: Double,
        kazitaBrandHidden: Boolean,
        kazitaStampLabel: String
    ) {
        val textLines = buildList {
            add(storeName)
            add("Comprobante $shortCode - ${formatDateTimeShort(sale.createdAtMs)}")
            if (sale.clientName.isNotBlank()) add("Cliente: ${sale.clientName.trim()}")
            add("Te atendio: $attendantFirst")
            if (lines.isEmpty()) {
                add("${sale.itemsSummary.ifBlank { "Compra" }} - ${formatCurrency(sale.totalAmount)}")
            } else {
                lines.forEach { line ->
                    add("${line.quantity} x ${line.productName} - ${formatCurrency(line.subtotal)}")
                }
            }
            if (sale.discountAmount > 0.01) {
                val codeLabel = sale.discountCode.trim().ifBlank { "PROMO" }
                add("Descuento ($codeLabel): -${formatCurrency(sale.discountAmount)}")
            }
            add("Total: ${formatCurrency(sale.totalAmount)} (${sale.resolvedPaymentMethod().label})")
            if (pendingBalance > 0.01) {
                add("Pagado: ${formatCurrency(paidAmount)} - Saldo: ${formatCurrency(pendingBalance)}")
            }
            add("Gracias por tu compra!")
            if (!kazitaBrandHidden) {
                add(kazitaStampLabel)
            }
        }
        val contentStream = buildString {
            append("BT\n/F1 11 Tf\n36 760 Td\n16 TL\n")
            textLines.forEachIndexed { idx, line ->
                val escaped = line
                    .replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)")
                if (idx > 0) append("T*\n")
                append("($escaped) Tj\n")
            }
            append("ET\n")
        }
        val objects = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 420 800] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n",
            "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n",
            "5 0 obj\n<< /Length ${contentStream.toByteArray(Charsets.UTF_8).size} >>\nstream\n$contentStream\nendstream\nendobj\n"
        )
        val sb = StringBuilder("%PDF-1.4\n")
        val offsets = mutableListOf(0)
        objects.forEach { obj ->
            offsets += sb.length
            sb.append(obj)
        }
        val xrefStart = sb.length
        sb.append("xref\n0 ${objects.size + 1}\n")
        sb.append("0000000000 65535 f \n")
        offsets.drop(1).forEach { off ->
            sb.append(String.format(java.util.Locale.US, "%010d 00000 n \n", off))
        }
        sb.append("trailer\n<< /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefStart\n%%EOF\n")
        outFile.writeText(sb.toString(), Charsets.UTF_8)
    }

    fun shareReceiptWhatsappText(
        context: Context,
        sale: KazitaSale,
        storeName: String
    ) {
        val message = buildSaleReceiptWhatsappText(
            sale = sale,
            storeName = storeName,
            fallbackAttendant = context.getString(R.string.catalog_attendant_fallback_name)
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.receipt_whatsapp_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareReceiptPdf(
        context: Context,
        pdfFile: File,
        sale: KazitaSale,
        storeName: String
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shortCode = sale.shortReceiptCode()
        val subject = context.getString(R.string.receipt_pdf_share_subject, shortCode, storeName.ifBlank { "Kazita" })
        val summaryText = buildSaleReceiptWhatsappText(
            sale = sale,
            storeName = storeName,
            fallbackAttendant = context.getString(R.string.catalog_attendant_fallback_name)
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, summaryText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.receipt_pdf_share_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }
}
