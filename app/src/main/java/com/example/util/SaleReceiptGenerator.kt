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
import com.example.data.model.CommissionPayout
import com.example.data.model.KazitaReturn
import com.example.data.model.KazitaReturnResolution
import com.example.data.model.KazitaSale
import com.example.data.model.PAYMENT_RECEIPT_FOOTER_LEGAL
import com.example.data.model.StorePayment
import com.example.data.model.buildCommissionPayoutWhatsappText
import com.example.data.model.buildReturnReceiptWhatsappText
import com.example.data.model.buildSaleReceiptWhatsappText
import com.example.data.model.buildStorePaymentReceiptWhatsappText
import com.example.data.model.buildWhatsappUrlForMessage
import com.example.data.model.extractAttendantFirstName
import com.example.data.model.formatCurrency
import com.example.data.model.formatDateTimeShort
import com.example.data.model.formatShortDate
import com.example.data.model.hasValidWhatsappNumber
import com.example.data.model.sanitizeMemberDisplayName
import com.example.data.model.sanitizeWhatsappNumber
import android.net.Uri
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
        kazitaBrandHidden: Boolean = false,
        paymentInfo: com.example.data.model.StorePaymentInfo? = null,
        bankInfoVisibility: com.example.data.model.ReceiptBankInfoVisibility = com.example.data.model.ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING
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
        val showBankInfo = paymentInfo != null && com.example.data.model.shouldShowBankInfoOnReceipt(
            visibility = bankInfoVisibility,
            pendingBalance = pendingBalance,
            paymentInfo = paymentInfo
        )
        val hasPaymentAdj = kotlin.math.abs(sale.paymentAdjustment) >= 0.5

        val rowHeight = 30f
        val extraClientHeight = if (sale.clientName.isNotBlank()) 20f else 0f
        val extraPromoHeight = if (sale.promoDiscountAmount > 0.01) 18f else 0f
        val extraDiscountHeight = if (sale.discountAmount > 0.01) 18f else 0f
        val extraPayAdjHeight = if (hasPaymentAdj) 18f else 0f
        val extraPendingHeight = if (pendingBalance > 0.01) 42f else 0f
        val planRows = sale.installmentPlan?.items?.size ?: 0
        val extraPlanHeight = if (planRows > 0) 32f + (planRows.coerceAtMost(24) * 14f) else 0f
        val extraGiftHeight = if (sale.giftCardCode.isNotBlank() && sale.giftCardAppliedAmount > 0.01) 18f else 0f
        val extraBankHeight = if (showBankInfo) 72f else 0f
        val calculatedHeight = (306f + extraClientHeight + extraPromoHeight + extraDiscountHeight + extraPayAdjHeight + extraPendingHeight + extraPlanHeight + extraGiftHeight + extraBankHeight + (lines.size.coerceAtLeast(1) * rowHeight))
            .toInt()
            .coerceIn(390, 1900)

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
                            val unitDetail = if (line.promoDiscount > 0.01) {
                                "${formatCurrency(line.unitPrice)} c/u • Promo −${formatCurrency(line.promoDiscount)}"
                            } else {
                                "${formatCurrency(line.unitPrice)} c/u"
                            }
                            canvas.drawText(
                                ellipsizeText(unitDetail, labelPaint, contentWidth - 20f),
                                MARGIN_H + 8f,
                                y + 12f,
                                labelPaint
                            )
                        }
                        y += rowHeight
                    }
                }

                y += 4f
                val promoExtraBox = if (sale.promoDiscountAmount > 0.01) 18f else 0f
                val discountExtraBox = if (sale.discountAmount > 0.01) 18f else 0f
                val payAdjExtraBox = if (hasPaymentAdj) 18f else 0f
                val boxHeight = (if (pendingBalance > 0.01) 82f else 54f) + promoExtraBox + discountExtraBox + payAdjExtraBox
                val totalRect = RectF(MARGIN_H, y, rightX, y + boxHeight)
                canvas.drawRoundRect(totalRect, 8f, 8f, totalBoxPaint)
                canvas.drawRoundRect(totalRect, 8f, 8f, totalBorderPaint)

                var innerY = y
                if (sale.promoDiscountAmount > 0.01) {
                    val promoTitle = sale.promoSummary.trim().ifBlank { "Promociones" }
                    canvas.drawText(ellipsizeText("Promo ($promoTitle)", labelPaint, contentWidth - 105f), MARGIN_H + 12f, innerY + 18f, labelPaint)
                    canvas.drawText("-${formatCurrency(sale.promoDiscountAmount)}", rightX - 12f, innerY + 18f, amountPaint)
                    innerY += 18f
                }
                if (sale.discountAmount > 0.01) {
                    val codeLabel = sale.discountCode.trim().ifBlank { "PROMO" }
                    canvas.drawText("Descuento ($codeLabel)", MARGIN_H + 12f, innerY + 18f, labelPaint)
                    canvas.drawText("-${formatCurrency(sale.discountAmount)}", rightX - 12f, innerY + 18f, amountPaint)
                    innerY += 18f
                }
                val displayMethodLabel = sale.paymentMethodLabel.trim().ifBlank { sale.resolvedPaymentMethod().label }
                if (hasPaymentAdj) {
                    val adjTitle = if (sale.paymentAdjustment < 0.0) {
                        "Descuento por $displayMethodLabel"
                    } else {
                        "Recargo por $displayMethodLabel"
                    }
                    val adjVal = if (sale.paymentAdjustment < 0.0) {
                        "-${formatCurrency(kotlin.math.abs(sale.paymentAdjustment))}"
                    } else {
                        "+${formatCurrency(sale.paymentAdjustment)}"
                    }
                    canvas.drawText(ellipsizeText(adjTitle, labelPaint, contentWidth - 105f), MARGIN_H + 12f, innerY + 18f, labelPaint)
                    canvas.drawText(adjVal, rightX - 12f, innerY + 18f, amountPaint)
                    innerY += 18f
                }

                canvas.drawText("TOTAL", MARGIN_H + 12f, innerY + 24f, boldBodyPaint)
                canvas.drawText(formatCurrency(sale.totalAmount), rightX - 12f, innerY + 25f, totalPaint)
                canvas.drawText(
                    "Forma de pago: $displayMethodLabel",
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

                if (sale.giftCardCode.isNotBlank() && sale.giftCardAppliedAmount > 0.01) {
                    y += boxHeight + 14f
                    canvas.drawText(
                        "Vale ${sale.giftCardCode}: -${formatCurrency(sale.giftCardAppliedAmount)}",
                        MARGIN_H + 12f,
                        y,
                        bodyPaint
                    )
                    y += 10f
                } else {
                    y += boxHeight + 22f
                }

                sale.installmentPlan?.let { plan ->
                    val evaluated = com.example.data.model.evaluateSaleInstallments(sale, emptyList())
                    canvas.drawLine(MARGIN_H, y - 6f, rightX, y - 6f, dividerPaint)
                    y += 10f
                    canvas.drawText(
                        "Plan de cuotas: ${plan.count} cuotas (${plan.frequency.label})",
                        MARGIN_H,
                        y,
                        boldBodyPaint
                    )
                    y += 14f
                    evaluated.forEach { ev ->
                        val statusTxt = "${ev.status.label} • ${formatCurrency(ev.item.amount)}"
                        canvas.drawText(
                            "Cuota ${ev.item.number}/${plan.count} • ${formatShortDate(ev.item.dueAtMs)}",
                            MARGIN_H + 6f,
                            y,
                            labelPaint
                        )
                        canvas.drawText(statusTxt, rightX, y, amountPaint)
                        y += 14f
                    }
                    y += 10f
                }

                if (showBankInfo && paymentInfo != null) {
                    canvas.drawLine(MARGIN_H, y - 6f, rightX, y - 6f, dividerPaint)
                    y += 10f
                    canvas.drawText(
                        context.getString(R.string.receipt_bank_info_header),
                        MARGIN_H,
                        y,
                        boldBodyPaint
                    )
                    y += 14f
                    if (paymentInfo.alias.isNotBlank()) {
                        canvas.drawText(ellipsizeText("Alias: ${paymentInfo.alias}", bodyPaint, contentWidth), MARGIN_H + 6f, y, bodyPaint)
                        y += 13f
                    }
                    if (paymentInfo.holderName.isNotBlank()) {
                        canvas.drawText(ellipsizeText("Titular: ${paymentInfo.holderName}", labelPaint, contentWidth), MARGIN_H + 6f, y, labelPaint)
                        y += 13f
                    }
                    if (paymentInfo.bankName.isNotBlank()) {
                        canvas.drawText(ellipsizeText("Banco / Billetera: ${paymentInfo.bankName}", labelPaint, contentWidth), MARGIN_H + 6f, y, labelPaint)
                        y += 13f
                    }
                    if (paymentInfo.cbuCvu.isNotBlank()) {
                        canvas.drawText(ellipsizeText("CBU/CVU: ${paymentInfo.cbuCvu}", labelPaint, contentWidth), MARGIN_H + 6f, y, labelPaint)
                        y += 13f
                    }
                    y += 8f
                }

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
                kazitaStampLabel = context.getString(R.string.made_with_kazita_stamp),
                paymentInfo = if (showBankInfo) paymentInfo else null
            )
        }
        return outFile
    }

    /**
     * Comprobante PDF de devolución o cambio para el cliente (sin costos, ganancia ni comisiones).
     */
    fun generateReturnReceiptPdf(
        context: Context,
        returnRecord: KazitaReturn,
        storeName: String,
        kazitaBrandHidden: Boolean = false
    ): File {
        val outDir = File(context.cacheDir, "receipt_pdfs").apply { mkdirs() }
        val shortCode = returnRecord.shortReturnCode()
        val safeSuffix = shortCode.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "DEVOLUCION" }
        val outFile = File(outDir, "devolucion_${safeSuffix}.pdf")
        val cleanStore = storeName.trim().ifBlank { "Kazita" }
        val titlePrefix = if (returnRecord.resolution == KazitaReturnResolution.CAMBIO) {
            "Comprobante de cambio"
        } else {
            "Comprobante de devolución"
        }

        val lineCount = (returnRecord.lines.size + returnRecord.exchangeLines.size).coerceAtLeast(1)
        val calculatedHeight = (330f + (lineCount * 24f)).toInt().coerceIn(400, 1460)

        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            style = Paint.Style.FILL
        }
        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15.5f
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
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#ECFDF5")
            style = Paint.Style.FILL
        }
        val boxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A7F3D0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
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
                val page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, calculatedHeight, 1).create())
                val canvas = page.canvas
                val contentWidth = PAGE_WIDTH - (MARGIN_H * 2f)
                val rightX = PAGE_WIDTH - MARGIN_H

                var y = MARGIN_V
                canvas.drawRoundRect(RectF(MARGIN_H, y, rightX, y + 64f), 10f, 10f, headerBgPaint)
                canvas.drawText(
                    ellipsizeText("$titlePrefix — $cleanStore", headerTitlePaint, contentWidth - 24f),
                    MARGIN_H + 12f,
                    y + 26f,
                    headerTitlePaint
                )
                canvas.drawText(
                    "$shortCode • Venta ${returnRecord.saleReceiptCode} • ${formatDateTimeShort(returnRecord.createdAtMs)}",
                    MARGIN_H + 12f,
                    y + 46f,
                    headerSubPaint
                )
                y += 82f

                if (returnRecord.clientName.isNotBlank()) {
                    canvas.drawText(ellipsizeText("Cliente: ${returnRecord.clientName.trim()}", boldBodyPaint, contentWidth), MARGIN_H, y, boldBodyPaint)
                    y += 16f
                }
                canvas.drawText("Motivo: ${returnRecord.reason.label}", MARGIN_H, y, labelPaint)
                y += 12f
                canvas.drawLine(MARGIN_H, y, rightX, y, dividerPaint)
                y += 18f

                canvas.drawText("Devuelto", MARGIN_H, y, labelPaint)
                canvas.drawText("Importe", rightX, y, amountPaint)
                y += 16f
                returnRecord.lines.forEach { line ->
                    canvas.drawText(
                        ellipsizeText("${line.quantity}x ${line.productName}", boldBodyPaint, contentWidth - 95f),
                        MARGIN_H,
                        y,
                        boldBodyPaint
                    )
                    canvas.drawText(formatCurrency(line.paidSubtotal), rightX, y, amountPaint)
                    y += 20f
                }

                if (returnRecord.exchangeLines.isNotEmpty()) {
                    y += 6f
                    canvas.drawText("Productos del cambio", MARGIN_H, y, labelPaint)
                    y += 16f
                    returnRecord.exchangeLines.forEach { ex ->
                        canvas.drawText(
                            ellipsizeText("${ex.quantity}x ${ex.productName}", boldBodyPaint, contentWidth - 95f),
                            MARGIN_H,
                            y,
                            boldBodyPaint
                        )
                        canvas.drawText(formatCurrency(ex.subtotal), rightX, y, amountPaint)
                        y += 20f
                    }
                }

                y += 8f
                val detailRows = buildList {
                    if (returnRecord.receivableReductionAmount > 0.01) {
                        add("Descontado de saldo" to formatCurrency(returnRecord.receivableReductionAmount))
                    }
                    if (returnRecord.cashRefundAmount > 0.01) {
                        add("Reembolso (${returnRecord.paymentMethod.label})" to formatCurrency(returnRecord.cashRefundAmount))
                    }
                    if (returnRecord.storeCreditGranted > 0.01) {
                        add("Saldo a favor acreditado" to formatCurrency(returnRecord.storeCreditGranted))
                    }
                    if (returnRecord.customerChargeAmount > 0.01) {
                        add("Diferencia abonada (${returnRecord.paymentMethod.label})" to formatCurrency(returnRecord.customerChargeAmount))
                    }
                }
                val boxH = 38f + (detailRows.size.coerceAtLeast(1) * 18f)
                val boxRect = RectF(MARGIN_H, y, rightX, y + boxH)
                canvas.drawRoundRect(boxRect, 8f, 8f, boxPaint)
                canvas.drawRoundRect(boxRect, 8f, 8f, boxBorderPaint)
                canvas.drawText("Resolución: ${returnRecord.resolution.label}", MARGIN_H + 12f, y + 20f, boldBodyPaint)
                var rowY = y + 40f
                detailRows.forEach { (k, v) ->
                    canvas.drawText(k, MARGIN_H + 12f, rowY, labelPaint)
                    canvas.drawText(v, rightX - 12f, rowY, amountPaint)
                    rowY += 18f
                }

                y += boxH + 22f
                canvas.drawText(cleanStore, PAGE_WIDTH / 2f, y, footerPaint)
                if (!kazitaBrandHidden) {
                    canvas.drawText(context.getString(R.string.made_with_kazita_stamp), PAGE_WIDTH / 2f, y + 14f, footerPaint)
                }

                pdfDocument.finishPage(page)
                FileOutputStream(outFile).use { fos -> pdfDocument.writeTo(fos) }
                wrotePdf = true
            } finally {
                runCatching { pdfDocument.close() }
            }
        } catch (_: Throwable) {
        }
        if (!wrotePdf || !outFile.exists() || outFile.length() == 0L) {
            val textLines = buildList {
                add("$titlePrefix - $cleanStore")
                add("$shortCode - Venta ${returnRecord.saleReceiptCode} - ${formatDateTimeShort(returnRecord.createdAtMs)}")
                if (returnRecord.clientName.isNotBlank()) add("Cliente: ${returnRecord.clientName.trim()}")
                add("Motivo: ${returnRecord.reason.label}")
                returnRecord.lines.forEach { l ->
                    add("Devuelto: ${l.quantity} x ${l.productName} (${formatCurrency(l.paidSubtotal)})")
                }
                returnRecord.exchangeLines.forEach { ex ->
                    add("Cambio: ${ex.quantity} x ${ex.productName} (${formatCurrency(ex.subtotal)})")
                }
                add("Resolucion: ${returnRecord.resolution.label}")
                if (returnRecord.receivableReductionAmount > 0.01) add("Saldo descontado: ${formatCurrency(returnRecord.receivableReductionAmount)}")
                if (returnRecord.cashRefundAmount > 0.01) add("Reembolso (${returnRecord.paymentMethod.label}): ${formatCurrency(returnRecord.cashRefundAmount)}")
                if (returnRecord.storeCreditGranted > 0.01) add("Saldo a favor: ${formatCurrency(returnRecord.storeCreditGranted)}")
                if (returnRecord.customerChargeAmount > 0.01) add("Diferencia (${returnRecord.paymentMethod.label}): ${formatCurrency(returnRecord.customerChargeAmount)}")
                if (!kazitaBrandHidden) add(context.getString(R.string.made_with_kazita_stamp))
            }
            writePlainLinesPdf(outFile, textLines)
        }
        return outFile
    }

    /**
     * Recibo PDF de liquidación de comisiones (solo ventas/devoluciones de la liquidación, neto pagado y firma de tienda).
     * Nunca expone costos ni ganancias de la tienda.
     */
    fun generateCommissionPayoutPdf(
        context: Context,
        payout: CommissionPayout,
        storeName: String,
        settledSales: List<KazitaSale>,
        settledReturns: List<KazitaReturn>,
        kazitaBrandHidden: Boolean = false
    ): File {
        val outDir = File(context.cacheDir, "receipt_pdfs").apply { mkdirs() }
        val shortCode = payout.shortPayoutCode()
        val safeSuffix = shortCode.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "COMISIONES" }
        val outFile = File(outDir, "comisiones_${safeSuffix}.pdf")
        val cleanStore = storeName.trim().ifBlank { "Kazita" }
        val cleanSeller = sanitizeMemberDisplayName(payout.sellerName, fallback = payout.sellerEmail.substringBefore("@"))

        val visibleSales = settledSales.take(25)
        val visibleReturns = settledReturns.take(15)
        val rowCount = (visibleSales.size + visibleReturns.size).coerceAtLeast(1)
        val calculatedHeight = (360f + (rowCount * 18f)).toInt().coerceIn(430, 1460)

        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            style = Paint.Style.FILL
        }
        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15.5f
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
        val netPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#064E3B")
            textSize = 14.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#ECFDF5")
            style = Paint.Style.FILL
        }
        val boxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A7F3D0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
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
                val page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, calculatedHeight, 1).create())
                val canvas = page.canvas
                val contentWidth = PAGE_WIDTH - (MARGIN_H * 2f)
                val rightX = PAGE_WIDTH - MARGIN_H

                var y = MARGIN_V
                canvas.drawRoundRect(RectF(MARGIN_H, y, rightX, y + 64f), 10f, 10f, headerBgPaint)
                canvas.drawText(
                    ellipsizeText("Recibo de comisiones — $cleanStore", headerTitlePaint, contentWidth - 24f),
                    MARGIN_H + 12f,
                    y + 26f,
                    headerTitlePaint
                )
                canvas.drawText(
                    "$shortCode • ${formatDateTimeShort(payout.paidAtMs)}",
                    MARGIN_H + 12f,
                    y + 46f,
                    headerSubPaint
                )
                y += 82f

                canvas.drawText("Vendedor/a: $cleanSeller", MARGIN_H, y, boldBodyPaint)
                y += 16f
                if (payout.periodLabel.isNotBlank()) {
                    canvas.drawText("Período: ${payout.periodLabel}", MARGIN_H, y, labelPaint)
                    y += 14f
                }
                canvas.drawLine(MARGIN_H, y, rightX, y, dividerPaint)
                y += 18f

                if (visibleSales.isNotEmpty()) {
                    canvas.drawText("Ventas liquidadas (${settledSales.size})", MARGIN_H, y, labelPaint)
                    canvas.drawText("Comisión", rightX, y, amountPaint)
                    y += 16f
                    visibleSales.forEach { s ->
                        val comm = if (s.hasCommissionSnapshot) s.commissionTotal else s.sellerProfitEarned
                        canvas.drawText(
                            ellipsizeText("${s.shortReceiptCode()} (${formatShortDate(s.createdAtMs)})", labelPaint, contentWidth - 95f),
                            MARGIN_H,
                            y,
                            labelPaint
                        )
                        canvas.drawText("+${formatCurrency(comm)}", rightX, y, amountPaint)
                        y += 17f
                    }
                }

                if (visibleReturns.isNotEmpty()) {
                    y += 4f
                    canvas.drawText("Devoluciones descontadas (${settledReturns.size})", MARGIN_H, y, labelPaint)
                    y += 16f
                    visibleReturns.forEach { r ->
                        canvas.drawText(
                            ellipsizeText("${r.shortReturnCode()} (${r.saleReceiptCode})", labelPaint, contentWidth - 95f),
                            MARGIN_H,
                            y,
                            labelPaint
                        )
                        canvas.drawText("−${formatCurrency(r.commissionReversed)}", rightX, y, amountPaint)
                        y += 17f
                    }
                }

                y += 8f
                val extraDed = if (payout.returnsDeduction > 0.01) 18f else 0f
                val boxH = 68f + extraDed
                val boxRect = RectF(MARGIN_H, y, rightX, y + boxH)
                canvas.drawRoundRect(boxRect, 8f, 8f, boxPaint)
                canvas.drawRoundRect(boxRect, 8f, 8f, boxBorderPaint)
                var innerY = y + 20f
                canvas.drawText("Comisión bruta", MARGIN_H + 12f, innerY, labelPaint)
                canvas.drawText(formatCurrency(payout.grossCommission), rightX - 12f, innerY, amountPaint)
                innerY += 18f
                if (payout.returnsDeduction > 0.01) {
                    canvas.drawText("Descuentos por devoluciones", MARGIN_H + 12f, innerY, labelPaint)
                    canvas.drawText("−${formatCurrency(payout.returnsDeduction)}", rightX - 12f, innerY, amountPaint)
                    innerY += 18f
                }
                canvas.drawText("NETO PAGADO (${payout.paymentMethod.label})", MARGIN_H + 12f, innerY + 4f, boldBodyPaint)
                canvas.drawText(formatCurrency(payout.netAmount), rightX - 12f, innerY + 5f, netPaint)

                y += boxH + 22f
                canvas.drawText("Firma de conformidad: $cleanStore", PAGE_WIDTH / 2f, y, footerPaint)
                if (!kazitaBrandHidden) {
                    canvas.drawText(context.getString(R.string.made_with_kazita_stamp), PAGE_WIDTH / 2f, y + 14f, footerPaint)
                }

                pdfDocument.finishPage(page)
                FileOutputStream(outFile).use { fos -> pdfDocument.writeTo(fos) }
                wrotePdf = true
            } finally {
                runCatching { pdfDocument.close() }
            }
        } catch (_: Throwable) {
        }
        if (!wrotePdf || !outFile.exists() || outFile.length() == 0L) {
            val textLines = buildList {
                add("Recibo de comisiones - $cleanStore")
                add("$shortCode - ${formatDateTimeShort(payout.paidAtMs)}")
                add("Vendedor/a: $cleanSeller")
                if (payout.periodLabel.isNotBlank()) add("Periodo: ${payout.periodLabel}")
                visibleSales.forEach { s ->
                    val comm = if (s.hasCommissionSnapshot) s.commissionTotal else s.sellerProfitEarned
                    add("${s.shortReceiptCode()} (${formatShortDate(s.createdAtMs)}): +${formatCurrency(comm)}")
                }
                visibleReturns.forEach { r ->
                    add("${r.shortReturnCode()} (${r.saleReceiptCode}): -${formatCurrency(r.commissionReversed)}")
                }
                add("Comision bruta: ${formatCurrency(payout.grossCommission)}")
                if (payout.returnsDeduction > 0.01) add("Descuentos: -${formatCurrency(payout.returnsDeduction)}")
                add("Neto pagado (${payout.paymentMethod.label}): ${formatCurrency(payout.netAmount)}")
                add("Firma de conformidad: $cleanStore")
                if (!kazitaBrandHidden) add(context.getString(R.string.made_with_kazita_stamp))
            }
            writePlainLinesPdf(outFile, textLines)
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
        kazitaStampLabel: String,
        paymentInfo: com.example.data.model.StorePaymentInfo? = null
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
                    val promoSuffix = if (line.promoDiscount > 0.01) " (Promo -${formatCurrency(line.promoDiscount)})" else ""
                    add("${line.quantity} x ${line.productName} - ${formatCurrency(line.subtotal)}$promoSuffix")
                }
            }
            if (sale.promoDiscountAmount > 0.01) {
                add("Promociones (${sale.promoSummary.ifBlank { "Aplicadas" }}): -${formatCurrency(sale.promoDiscountAmount)}")
            }
            if (sale.discountAmount > 0.01) {
                val codeLabel = sale.discountCode.trim().ifBlank { "PROMO" }
                add("Descuento ($codeLabel): -${formatCurrency(sale.discountAmount)}")
            }
            val displayMethod = sale.paymentMethodLabel.trim().ifBlank { sale.resolvedPaymentMethod().label }
            if (kotlin.math.abs(sale.paymentAdjustment) >= 0.5) {
                if (sale.paymentAdjustment < 0.0) {
                    add("Descuento por $displayMethod: -${formatCurrency(kotlin.math.abs(sale.paymentAdjustment))}")
                } else {
                    add("Recargo por $displayMethod: +${formatCurrency(sale.paymentAdjustment)}")
                }
            }
            add("Total: ${formatCurrency(sale.totalAmount)} ($displayMethod)")
            if (pendingBalance > 0.01) {
                add("Pagado: ${formatCurrency(paidAmount)} - Saldo: ${formatCurrency(pendingBalance)}")
            }
            if (paymentInfo != null) {
                add("Datos para transferir:")
                if (paymentInfo.alias.isNotBlank()) add("Alias: ${paymentInfo.alias}")
                if (paymentInfo.holderName.isNotBlank()) add("Titular: ${paymentInfo.holderName}")
                if (paymentInfo.bankName.isNotBlank()) add("Banco: ${paymentInfo.bankName}")
                if (paymentInfo.cbuCvu.isNotBlank()) add("CBU/CVU: ${paymentInfo.cbuCvu}")
            }
            add("Gracias por tu compra!")
            if (!kazitaBrandHidden) {
                add(kazitaStampLabel)
            }
        }
        writePlainLinesPdf(outFile, textLines)
    }

    private fun writePlainLinesPdf(outFile: File, textLines: List<String>) {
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
        storeName: String,
        paymentInfo: com.example.data.model.StorePaymentInfo? = null,
        bankInfoVisibility: com.example.data.model.ReceiptBankInfoVisibility = com.example.data.model.ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING
    ) {
        val message = buildSaleReceiptWhatsappText(
            sale = sale,
            storeName = storeName,
            fallbackAttendant = context.getString(R.string.catalog_attendant_fallback_name),
            paymentInfo = paymentInfo,
            bankInfoVisibility = bankInfoVisibility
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
        storeName: String,
        paymentInfo: com.example.data.model.StorePaymentInfo? = null,
        bankInfoVisibility: com.example.data.model.ReceiptBankInfoVisibility = com.example.data.model.ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING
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
            fallbackAttendant = context.getString(R.string.catalog_attendant_fallback_name),
            paymentInfo = paymentInfo,
            bankInfoVisibility = bankInfoVisibility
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

    fun shareReturnReceiptWhatsappText(
        context: Context,
        returnRecord: KazitaReturn,
        storeName: String
    ) {
        val message = buildReturnReceiptWhatsappText(returnRecord, storeName)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.return_receipt_whatsapp_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareReturnReceiptPdf(
        context: Context,
        pdfFile: File,
        returnRecord: KazitaReturn,
        storeName: String
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val subject = context.getString(
            R.string.return_receipt_pdf_subject,
            returnRecord.shortReturnCode(),
            storeName.ifBlank { "Kazita" }
        )
        val summaryText = buildReturnReceiptWhatsappText(returnRecord, storeName)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, summaryText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.return_receipt_pdf_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareCommissionPayoutWhatsappText(
        context: Context,
        payout: CommissionPayout,
        storeName: String,
        settledSales: List<KazitaSale>,
        settledReturns: List<KazitaReturn>
    ) {
        val message = buildCommissionPayoutWhatsappText(payout, storeName, settledSales, settledReturns)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.commissions_receipt_whatsapp_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareCommissionPayoutPdf(
        context: Context,
        pdfFile: File,
        payout: CommissionPayout,
        storeName: String,
        settledSales: List<KazitaSale>,
        settledReturns: List<KazitaReturn>
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val subject = context.getString(
            R.string.commissions_receipt_pdf_subject,
            payout.shortPayoutCode(),
            storeName.ifBlank { "Kazita" }
        )
        val summaryText = buildCommissionPayoutWhatsappText(payout, storeName, settledSales, settledReturns)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, summaryText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.commissions_receipt_pdf_chooser)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun generateStorePaymentReceiptPdf(
        context: Context,
        payment: StorePayment,
        storeNameFallback: String = "",
        ownerNameFallback: String = "",
        issuerNameFallback: String = "",
        issuerContactFallback: String = ""
    ): File {
        val outDir = File(context.cacheDir, "receipt_pdfs").apply { mkdirs() }
        val receiptCode = payment.effectiveReceiptNumber()
        val safeSuffix = receiptCode.filter { it.isLetterOrDigit() || it == '-' }.ifBlank { "RECIBO" }
        val outFile = File(outDir, "recibo_${safeSuffix}.pdf")

        val storeName = payment.storeName.trim().ifBlank { storeNameFallback.trim().ifBlank { "Tienda" } }
        val ownerName = payment.ownerName.trim().ifBlank { ownerNameFallback.trim() }
        val concept = payment.concept.trim().ifBlank { "Renovación de plan" }
        val periodStart = formatShortDate(payment.effectivePeriodStartMs())
        val periodEnd = formatShortDate(payment.effectivePeriodEndMs())
        val paidDate = formatShortDate(payment.paidAtMs)
        val method = payment.paymentMethod.trim()
        val issuerName = payment.issuerName.trim().ifBlank { issuerNameFallback.trim().ifBlank { "Kazita" } }
        val issuerContact = payment.issuerContact.trim().ifBlank { issuerContactFallback.trim() }
        val kazitaStamp = context.getString(R.string.made_with_kazita_stamp)

        val extraHeight = (if (ownerName.isNotBlank()) 18 else 0) +
            (if (method.isNotBlank()) 18 else 0) +
            (if (payment.note.isNotBlank()) 30 else 0) +
            (if (issuerContact.isNotBlank()) 16 else 0)
        val pageHeight = (400 + extraHeight).coerceIn(400, 900)

        try {
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, pageHeight, 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#064E3B") }
                val headerTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 16.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val headerSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
                val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#0F172A")
                    textSize = 11.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#064E3B")
                    textSize = 18f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#CBD5E1")
                    strokeWidth = 1f
                }
                val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#F1F5F9")
                    style = Paint.Style.FILL
                }
                val legalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#64748B")
                    textSize = 9.5f
                }

                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 82f, headerBg)
                canvas.drawText(ellipsizeText(issuerName, headerTitle, PAGE_WIDTH - MARGIN_H * 2), MARGIN_H, 36f, headerTitle)
                canvas.drawText("Recibo de pago $receiptCode", MARGIN_H, 58f, headerSub)
                if (issuerContact.isNotBlank()) {
                    canvas.drawText(ellipsizeText(issuerContact, headerSub, PAGE_WIDTH - MARGIN_H * 2), MARGIN_H, 73f, headerSub)
                }

                var y = 110f
                val maxW = PAGE_WIDTH - MARGIN_H * 2

                fun drawPair(label: String, value: String) {
                    canvas.drawText(label, MARGIN_H, y, labelPaint)
                    val valueText = ellipsizeText(value, boldPaint, maxW - 115f)
                    val vx = PAGE_WIDTH - MARGIN_H - boldPaint.measureText(valueText)
                    canvas.drawText(valueText, vx, y, boldPaint)
                    y += 20f
                }

                drawPair("Tienda", storeName)
                if (ownerName.isNotBlank()) drawPair("Dueño / Titular", ownerName)
                drawPair("Concepto", concept)
                drawPair("Período", "$periodStart al $periodEnd (+${payment.days} d)")
                drawPair("Fecha de pago", paidDate)
                if (method.isNotBlank()) drawPair("Forma de pago", method)

                if (payment.note.isNotBlank()) {
                    y += 4f
                    canvas.drawText("Nota: ${ellipsizeText(payment.note.trim(), bodyPaint, maxW - 35f)}", MARGIN_H, y, bodyPaint)
                    y += 20f
                }

                y += 8f
                canvas.drawLine(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y, dividerPaint)
                y += 18f

                val totalBox = RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + 54f)
                canvas.drawRoundRect(totalBox, 10f, 10f, cardBg)
                canvas.drawText("MONTO ABONADO", MARGIN_H + 14f, y + 21f, labelPaint)
                canvas.drawText(formatCurrency(payment.amount), MARGIN_H + 14f, y + 43f, totalPaint)
                y += 76f

                canvas.drawLine(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y, dividerPaint)
                y += 20f

                if (!payment.kazitaBrandHidden) {
                    canvas.drawText(kazitaStamp, MARGIN_H, y, bodyPaint)
                    y += 16f
                }
                canvas.drawText(PAYMENT_RECEIPT_FOOTER_LEGAL, MARGIN_H, y, legalPaint)

                document.finishPage(page)
                FileOutputStream(outFile).use { fos -> document.writeTo(fos) }
            } finally {
                document.close()
            }
        } catch (_: Throwable) {
            val textLines = buildList {
                add(issuerName)
                if (issuerContact.isNotBlank()) add(issuerContact)
                add("Recibo de pago: $receiptCode")
                add("Tienda: $storeName")
                if (ownerName.isNotBlank()) add("Dueno / Titular: $ownerName")
                add("Concepto: $concept")
                add("Periodo: $periodStart al $periodEnd (+${payment.days} dias)")
                add("Monto: ${formatCurrency(payment.amount)}")
                if (method.isNotBlank()) add("Forma de pago: $method")
                add("Fecha de pago: $paidDate")
                if (payment.note.isNotBlank()) add("Nota: ${payment.note.trim()}")
                if (!payment.kazitaBrandHidden) add(kazitaStamp)
                add(PAYMENT_RECEIPT_FOOTER_LEGAL)
            }
            writePlainLinesPdf(outFile, textLines)
        }
        return outFile
    }

    fun shareStorePaymentReceiptWhatsappText(
        context: Context,
        payment: StorePayment,
        ownerPhone: String = "",
        storeNameFallback: String = "",
        ownerNameFallback: String = "",
        issuerNameFallback: String = "",
        issuerContactFallback: String = ""
    ) {
        val message = buildStorePaymentReceiptWhatsappText(
            payment = payment,
            storeNameFallback = storeNameFallback,
            ownerNameFallback = ownerNameFallback,
            issuerNameFallback = issuerNameFallback,
            issuerContactFallback = issuerContactFallback
        )
        val digits = sanitizeWhatsappNumber(ownerPhone)
        val intent = if (hasValidWhatsappNumber(digits)) {
            Intent(Intent.ACTION_VIEW, Uri.parse(buildWhatsappUrlForMessage(digits, message))).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            Intent.createChooser(sendIntent, context.getString(R.string.payment_receipt_whatsapp_chooser)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
    }

    fun shareStorePaymentReceiptPdf(
        context: Context,
        pdfFile: File,
        payment: StorePayment,
        storeNameFallback: String = "",
        ownerNameFallback: String = "",
        issuerNameFallback: String = "",
        issuerContactFallback: String = ""
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val receiptCode = payment.effectiveReceiptNumber()
        val storeName = payment.storeName.trim().ifBlank { storeNameFallback.trim().ifBlank { "Kazita" } }
        val subject = context.getString(R.string.payment_receipt_pdf_subject, receiptCode, storeName)
        val summaryText = buildStorePaymentReceiptWhatsappText(
            payment = payment,
            storeNameFallback = storeNameFallback,
            ownerNameFallback = ownerNameFallback,
            issuerNameFallback = issuerNameFallback,
            issuerContactFallback = issuerContactFallback
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, summaryText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.payment_receipt_pdf_chooser)).apply {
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
