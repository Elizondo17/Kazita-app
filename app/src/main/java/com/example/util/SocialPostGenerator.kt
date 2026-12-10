package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.R
import com.example.data.model.KazitaProduct
import com.example.data.model.ProductOffer
import com.example.data.model.SocialPostFormat
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialPostTemplate
import com.example.data.model.StoreSummary
import com.example.data.model.chunkSocialPostPages
import com.example.data.model.computeSocialPostGridSpec
import com.example.data.model.formatCurrency
import com.example.data.model.resolveSocialStockBadgeText
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

data class SocialPostRenderRequest(
    val store: StoreSummary,
    val products: List<KazitaProduct>,
    val prefs: SocialPostPreferences,
    val catalogUrl: String,
    val contactWhatsapp: String = "",
    val hiddenPriceProductIds: Set<String> = emptySet(),
    val offerOverrides: Map<String, ProductOffer> = emptyMap(),
    val nowMs: Long = System.currentTimeMillis()
)

object SocialPostGenerator {

    private data class TemplatePalette(
        val bgStart: Int,
        val bgEnd: Int,
        val cardBg: Int,
        val cardBorder: Int,
        val titleColor: Int,
        val subtitleColor: Int,
        val bodyColor: Int,
        val priceColor: Int,
        val strikeColor: Int,
        val badgeOfferBg: Int,
        val badgeOfferText: Int,
        val badgeStockBg: Int,
        val badgeStockText: Int,
        val footerBg: Int,
        val footerText: Int,
        val accentHighlight: Int
    )

    private fun resolveTemplatePalette(
        template: SocialPostTemplate,
        store: StoreSummary
    ): TemplatePalette {
        val storePrimary = store.primaryColorHex.toInt()
        val storeAccent = store.accentColorHex.toInt()
        return when (template) {
            SocialPostTemplate.CLASICA -> TemplatePalette(
                bgStart = Color.parseColor("#F8FAFC"),
                bgEnd = blendColors(storePrimary, Color.WHITE, 0.86f),
                cardBg = Color.WHITE,
                cardBorder = Color.parseColor("#E2E8F0"),
                titleColor = Color.parseColor("#0F172A"),
                subtitleColor = Color.parseColor("#475569"),
                bodyColor = Color.parseColor("#1E293B"),
                priceColor = storePrimary,
                strikeColor = Color.parseColor("#94A3B8"),
                badgeOfferBg = storeAccent,
                badgeOfferText = Color.WHITE,
                badgeStockBg = Color.parseColor("#ECFDF5"),
                badgeStockText = Color.parseColor("#047857"),
                footerBg = storePrimary,
                footerText = Color.WHITE,
                accentHighlight = storeAccent
            )
            SocialPostTemplate.MODERNA -> TemplatePalette(
                bgStart = Color.WHITE,
                bgEnd = Color.parseColor("#F1F5F9"),
                cardBg = Color.WHITE,
                cardBorder = blendColors(storePrimary, Color.WHITE, 0.68f),
                titleColor = Color.parseColor("#090D16"),
                subtitleColor = Color.parseColor("#475569"),
                bodyColor = Color.parseColor("#0F172A"),
                priceColor = storeAccent,
                strikeColor = Color.parseColor("#94A3B8"),
                badgeOfferBg = Color.parseColor("#DC2626"),
                badgeOfferText = Color.WHITE,
                badgeStockBg = blendColors(storePrimary, Color.WHITE, 0.85f),
                badgeStockText = storePrimary,
                footerBg = Color.parseColor("#0F172A"),
                footerText = Color.WHITE,
                accentHighlight = storePrimary
            )
            SocialPostTemplate.OSCURA -> TemplatePalette(
                bgStart = Color.parseColor("#090D16"),
                bgEnd = blendColors(storePrimary, Color.parseColor("#0F172A"), 0.78f),
                cardBg = Color.parseColor("#1E293B"),
                cardBorder = Color.parseColor("#334155"),
                titleColor = Color.WHITE,
                subtitleColor = Color.parseColor("#CBD5E1"),
                bodyColor = Color.parseColor("#F8FAFC"),
                priceColor = Color.parseColor("#34D399"),
                strikeColor = Color.parseColor("#94A3B8"),
                badgeOfferBg = storeAccent,
                badgeOfferText = Color.WHITE,
                badgeStockBg = Color.parseColor("#064E3B"),
                badgeStockText = Color.parseColor("#A7F3D0"),
                footerBg = Color.parseColor("#111827"),
                footerText = Color.WHITE,
                accentHighlight = storeAccent
            )
            SocialPostTemplate.VIBRANTE -> TemplatePalette(
                bgStart = storePrimary,
                bgEnd = blendColors(storeAccent, storePrimary, 0.35f),
                cardBg = Color.WHITE,
                cardBorder = Color.argb(60, 255, 255, 255),
                titleColor = Color.WHITE,
                subtitleColor = Color.argb(230, 255, 255, 255),
                bodyColor = Color.parseColor("#0F172A"),
                priceColor = storePrimary,
                strikeColor = Color.parseColor("#94A3B8"),
                badgeOfferBg = storeAccent,
                badgeOfferText = Color.WHITE,
                badgeStockBg = Color.parseColor("#FEF3C7"),
                badgeStockText = Color.parseColor("#B45309"),
                footerBg = Color.argb(235, 15, 23, 42),
                footerText = Color.WHITE,
                accentHighlight = storeAccent
            )
        }
    }

    suspend fun generateSocialPostBitmaps(
        context: Context,
        request: SocialPostRenderRequest
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val pages = chunkSocialPostPages(request.products, maxTotal = 12, maxPerPage = 9)
        if (pages.isEmpty()) return@withContext emptyList()

        val photoBitmaps = hashMapOf<String, Bitmap?>()
        pages.flatten().forEach { prod ->
            val url = prod.photoUrl.trim()
            if (url.isNotBlank() && !photoBitmaps.containsKey(url)) {
                photoBitmaps[url] = loadDownsampledBitmap(context, url, 512)
            }
        }
        val logoUrl = request.store.customLogoUri.trim()
        val logoBitmap = if (logoUrl.isNotBlank()) loadDownsampledBitmap(context, logoUrl, 192) else null

        val qrBitmap = if (request.prefs.includeQr && request.catalogUrl.isNotBlank()) {
            createQrCodeBitmap(
                content = request.catalogUrl,
                sizePx = 220,
                darkColor = Color.parseColor("#0F172A")
            )
        } else null

        pages.mapIndexed { pageIdx, pageProducts ->
            renderSinglePageBitmap(
                request = request,
                pageProducts = pageProducts,
                pageIndex = pageIdx,
                totalPages = pages.size,
                photoBitmaps = photoBitmaps,
                logoBitmap = logoBitmap,
                qrBitmap = qrBitmap
            )
        }
    }

    suspend fun generateSocialPostFiles(
        context: Context,
        request: SocialPostRenderRequest
    ): List<File> = withContext(Dispatchers.IO) {
        val bitmaps = generateSocialPostBitmaps(context, request)
        val outDir = File(context.cacheDir, "social_posts").apply { mkdirs() }
        // Clean old generated files so cache doesn't grow indefinitely
        outDir.listFiles()?.forEach { old -> runCatching { old.delete() } }

        val stamp = System.currentTimeMillis()
        bitmaps.mapIndexed { idx, bmp ->
            val file = File(outDir, "kazita_post_${stamp}_${idx + 1}.png")
            FileOutputStream(file).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bmp.recycle()
            file
        }
    }

    private fun renderSinglePageBitmap(
        request: SocialPostRenderRequest,
        pageProducts: List<KazitaProduct>,
        pageIndex: Int,
        totalPages: Int,
        photoBitmaps: Map<String, Bitmap?>,
        logoBitmap: Bitmap?,
        qrBitmap: Bitmap?
    ): Bitmap {
        val format = request.prefs.format()
        val template = request.prefs.template()
        val pal = resolveTemplatePalette(template, request.store)
        val w = format.widthPx.toFloat()
        val h = format.heightPx.toFloat()
        val bmp = Bitmap.createBitmap(format.widthPx, format.heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // 1. Background gradient + subtle geometric accents
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, pal.bgStart, pal.bgEnd, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val decorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (template) {
                SocialPostTemplate.VIBRANTE -> Color.argb(28, 255, 255, 255)
                SocialPostTemplate.OSCURA -> Color.argb(26, 255, 255, 255)
                else -> Color.argb(18, Color.red(pal.accentHighlight), Color.green(pal.accentHighlight), Color.blue(pal.accentHighlight))
            }
        }
        canvas.drawCircle(w * 0.92f, h * 0.08f, w * 0.28f, decorPaint)
        canvas.drawCircle(w * 0.06f, h * 0.88f, w * 0.24f, decorPaint)

        // Safe margins (Stories get extra top/bottom clearance for platform overlays)
        val marginH = 54f
        val topSafe = if (format == SocialPostFormat.STORY_9_16) 110f else 48f
        val bottomSafe = if (format == SocialPostFormat.STORY_9_16) 120f else 48f
        val contentWidth = w - marginH * 2f

        // 2. Header section: Store Logo + Store Name + Parte X de Y + Headline + Promo validity
        var cursorY = topSafe
        val headerRowHeight = 76f
        val avatarSize = 68f
        val cleanStoreName = request.store.name.trim().ifBlank { "Kazita" }

        // Avatar circle / logo
        val avatarRect = RectF(marginH, cursorY, marginH + avatarSize, cursorY + avatarSize)
        if (logoBitmap != null) {
            canvas.save()
            val clipPath = Path().apply {
                addRoundRect(avatarRect, 18f, 18f, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            drawCenterCropBitmap(canvas, logoBitmap, avatarRect)
            canvas.restore()
        } else {
            val avPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (template == SocialPostTemplate.VIBRANTE) Color.WHITE else request.store.primaryColorHex.toInt()
            }
            canvas.drawRoundRect(avatarRect, 18f, 18f, avPaint)
            val initLetter = cleanStoreName.firstOrNull()?.uppercaseChar()?.toString() ?: "K"
            val initPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (template == SocialPostTemplate.VIBRANTE) request.store.primaryColorHex.toInt() else Color.WHITE
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(initLetter, avatarRect.centerX(), avatarRect.centerY() + 12f, initPaint)
        }

        val storeNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.titleColor
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textStartX = marginH + avatarSize + 20f
        val pageBadgeWidth = if (totalPages > 1) 170f else 0f
        canvas.drawText(
            ellipsize(cleanStoreName, storeNamePaint, contentWidth - avatarSize - 24f - pageBadgeWidth),
            textStartX,
            cursorY + 34f,
            storeNamePaint
        )

        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.subtitleColor
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headline = request.prefs.headline.trim().ifBlank { "Disponibles ahora" }
        canvas.drawText(
            ellipsize(headline, subHeaderPaint, contentWidth - avatarSize - 24f),
            textStartX,
            cursorY + 66f,
            subHeaderPaint
        )

        if (totalPages > 1) {
            val partLabel = "Parte ${pageIndex + 1} de $totalPages"
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.badgeOfferBg
            }
            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.badgeOfferText
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val pillW = pillTextPaint.measureText(partLabel) + 32f
            val pillRect = RectF(w - marginH - pillW, cursorY + 4f, w - marginH, cursorY + 42f)
            canvas.drawRoundRect(pillRect, 20f, 20f, pillPaint)
            canvas.drawText(partLabel, pillRect.centerX(), pillRect.centerY() + 7f, pillTextPaint)
        }

        cursorY += headerRowHeight + 14f

        val promoValidity = request.prefs.promoValidity.trim()
        if (promoValidity.isNotBlank()) {
            val valTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (template == SocialPostTemplate.OSCURA) Color.parseColor("#FDE68A") else pal.accentHighlight
                textSize = 22f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(
                ellipsize("🗓️ $promoValidity", valTextPaint, contentWidth),
                marginH,
                cursorY + 22f,
                valTextPaint
            )
            cursorY += 36f
        }

        // 3. Reserve footer height
        val promoCodeNote = request.prefs.promoCodeNote.trim()
        val promoBannerHeight = if (promoCodeNote.isNotBlank()) 56f else 0f
        val footerHeight = if (qrBitmap != null) 184f else 132f
        val footerTop = h - bottomSafe - footerHeight
        val gridTop = cursorY + 8f
        val gridBottom = footerTop - promoBannerHeight - 20f

        // 4. Adaptive Product Grid
        val spec = computeSocialPostGridSpec(pageProducts.size)
        val gap = if (spec.columns == 3 || spec.rows >= 3) 20f else 26f
        val availGridH = (gridBottom - gridTop).coerceAtLeast(240f)
        val cellW = (contentWidth - gap * (spec.columns - 1)) / spec.columns
        val cellH = (availGridH - gap * (spec.rows - 1)) / spec.rows

        pageProducts.forEachIndexed { idx, prod ->
            val col = idx % spec.columns
            val row = idx / spec.columns
            val left = marginH + col * (cellW + gap)
            val top = gridTop + row * (cellH + gap)
            val cardRect = RectF(left, top, left + cellW, top + cellH)
            drawProductCard(
                canvas = canvas,
                rect = cardRect,
                product = prod,
                template = template,
                pal = pal,
                request = request,
                photoBitmap = photoBitmaps[prod.photoUrl.trim()],
                isSingleHero = pageProducts.size == 1,
                compact = spec.columns >= 3 || spec.rows >= 3
            )
        }

        // 5. Optional discount code strip above footer
        if (promoCodeNote.isNotBlank()) {
            val stripTop = footerTop - promoBannerHeight - 8f
            val stripRect = RectF(marginH, stripTop, w - marginH, stripTop + promoBannerHeight - 8f)
            val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.badgeOfferBg
            }
            canvas.drawRoundRect(stripRect, 16f, 16f, stripPaint)
            val stripTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.badgeOfferText
                textSize = 23f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                ellipsize("🏷️ $promoCodeNote", stripTextPaint, stripRect.width() - 32f),
                stripRect.centerX(),
                stripRect.centerY() + 8f,
                stripTextPaint
            )
        }

        // 6. Footer CTA + optional WhatsApp + optional link + optional QR
        val footerRect = RectF(marginH, footerTop, w - marginH, footerTop + footerHeight)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.footerBg
        }
        canvas.drawRoundRect(footerRect, 24f, 24f, footerPaint)

        val qrBoxSize = if (qrBitmap != null) 144f else 0f
        val footerTextMaxW = footerRect.width() - 52f - (if (qrBitmap != null) qrBoxSize + 24f else 0f)
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.footerText
            textSize = if (qrBitmap != null) 28f else 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaFooterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, Color.red(pal.footerText), Color.green(pal.footerText), Color.blue(pal.footerText))
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val ctaText = request.prefs.ctaText.trim().ifBlank { "Consultá por WhatsApp 📲" }
        var fy = footerRect.top + (if (qrBitmap != null) 54f else 48f)
        canvas.drawText(
            ellipsize(ctaText, ctaPaint, footerTextMaxW),
            footerRect.left + 26f,
            fy,
            ctaPaint
        )
        if (request.prefs.includePhone && request.contactWhatsapp.isNotBlank()) {
            fy += 36f
            canvas.drawText(
                ellipsize("WhatsApp: ${request.contactWhatsapp}", metaFooterPaint, footerTextMaxW),
                footerRect.left + 26f,
                fy,
                metaFooterPaint
            )
        }
        if (request.prefs.includeLink && request.catalogUrl.isNotBlank()) {
            fy += 34f
            val compactUrl = request.catalogUrl.removePrefix("https://").removePrefix("http://")
            canvas.drawText(
                ellipsize(compactUrl, metaFooterPaint, footerTextMaxW),
                footerRect.left + 26f,
                fy,
                metaFooterPaint
            )
        }

        if (qrBitmap != null) {
            val qrBgRect = RectF(
                footerRect.right - 20f - qrBoxSize,
                footerRect.centerY() - qrBoxSize / 2f,
                footerRect.right - 20f,
                footerRect.centerY() + qrBoxSize / 2f
            )
            val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(qrBgRect, 14f, 14f, whitePaint)
            val qrDrawRect = RectF(
                qrBgRect.left + 8f,
                qrBgRect.top + 8f,
                qrBgRect.right - 8f,
                qrBgRect.bottom - 8f
            )
            canvas.drawBitmap(qrBitmap, null, qrDrawRect, null)
        }

        return bmp
    }

    private fun drawProductCard(
        canvas: Canvas,
        rect: RectF,
        product: KazitaProduct,
        template: SocialPostTemplate,
        pal: TemplatePalette,
        request: SocialPostRenderRequest,
        photoBitmap: Bitmap?,
        isSingleHero: Boolean,
        compact: Boolean
    ) {
        val corner = if (compact) 20f else 26f
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (template == SocialPostTemplate.OSCURA) Color.argb(80, 0, 0, 0) else Color.argb(26, 15, 23, 42)
        }
        val shadowRect = RectF(rect.left, rect.top + 6f, rect.right, rect.bottom + 8f)
        canvas.drawRoundRect(shadowRect, corner, corner, shadowPaint)

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.cardBg }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.cardBorder
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(rect, corner, corner, cardBgPaint)
        canvas.drawRoundRect(rect, corner, corner, cardBorderPaint)

        val pad = if (compact) 14f else 20f
        val innerW = rect.width() - pad * 2f
        val imageFraction = when {
            isSingleHero -> 0.62f
            compact -> 0.50f
            else -> 0.56f
        }
        val imgRect = RectF(
            rect.left + pad,
            rect.top + pad,
            rect.right - pad,
            rect.top + pad + ((rect.height() - pad * 2f) * imageFraction)
        )

        // Draw photo or colored initial card
        canvas.save()
        val imgPath = Path().apply {
            addRoundRect(imgRect, corner * 0.72f, corner * 0.72f, Path.Direction.CW)
        }
        canvas.clipPath(imgPath)
        if (photoBitmap != null) {
            drawCenterCropBitmap(canvas, photoBitmap, imgRect)
        } else {
            val tintBg = blendColors(
                request.store.primaryColorHex.toInt(),
                if (template == SocialPostTemplate.OSCURA) Color.parseColor("#0F172A") else Color.WHITE,
                0.78f
            )
            val placeholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tintBg }
            canvas.drawRect(imgRect, placeholderPaint)
            val letter = product.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
            val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (template == SocialPostTemplate.OSCURA) Color.WHITE else request.store.primaryColorHex.toInt()
                textSize = min(imgRect.width(), imgRect.height()) * 0.36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                letter,
                imgRect.centerX(),
                imgRect.centerY() + (letterPaint.textSize * 0.35f),
                letterPaint
            )
        }
        canvas.restore()

        val eff = product.resolveEffectivePriceWithOverride(
            overrideOffer = request.offerOverrides[product.id],
            nowMs = request.nowMs
        )
        // Offer seal on top-left of image
        if (eff.hasActiveOffer) {
            val sealText = if (eff.activeLabel.equals("OFERTA", ignoreCase = true)) {
                "-${eff.discountPercent}%"
            } else {
                "${eff.activeLabel.uppercase()} -${eff.discountPercent}%"
            }
            val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.badgeOfferBg }
            val sealTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.badgeOfferText
                textSize = if (compact) 17f else 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val maxSealW = imgRect.width() - 16f
            val clippedSeal = ellipsize(sealText, sealTextPaint, maxSealW - 22f)
            val sealW = (sealTextPaint.measureText(clippedSeal) + 24f).coerceAtMost(maxSealW)
            val sealH = if (compact) 30f else 36f
            val sealRect = RectF(imgRect.left + 10f, imgRect.top + 10f, imgRect.left + 10f + sealW, imgRect.top + 10f + sealH)
            canvas.drawRoundRect(sealRect, 14f, 14f, sealPaint)
            canvas.drawText(
                clippedSeal,
                sealRect.left + 12f,
                sealRect.centerY() + (sealTextPaint.textSize * 0.34f),
                sealTextPaint
            )
        }

        // Stock display badge (NEVER exact stock count)
        val stockText = resolveSocialStockBadgeText(product, request.prefs.stockDisplay())
        if (!stockText.isNullOrBlank()) {
            val isLast = stockText.contains("Últimas", ignoreCase = true)
            val stockBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLast) Color.parseColor("#FEF3C7") else pal.badgeStockBg
            }
            val stockTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLast) Color.parseColor("#B45309") else pal.badgeStockText
                textSize = if (compact) 15f else 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val badgeW = (stockTextPaint.measureText(stockText) + 20f).coerceAtMost(imgRect.width() - 16f)
            val badgeH = if (compact) 26f else 32f
            val stockRect = RectF(
                imgRect.right - 10f - badgeW,
                imgRect.bottom - 10f - badgeH,
                imgRect.right - 10f,
                imgRect.bottom - 10f
            )
            canvas.drawRoundRect(stockRect, 12f, 12f, stockBg)
            canvas.drawText(
                ellipsize(stockText, stockTextPaint, badgeW - 14f),
                stockRect.left + 10f,
                stockRect.centerY() + (stockTextPaint.textSize * 0.34f),
                stockTextPaint
            )
        }

        // Product title & prices below image
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.bodyColor
            textSize = when {
                isSingleHero -> 36f
                compact -> 21f
                else -> 26f
            }
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val lineStep = namePaint.textSize * 1.18f
        val textTop = imgRect.bottom + (if (compact) 14f else 20f)
        val wrappedLines = wrapTwoLines(product.name.trim(), namePaint, innerW)
        var textY = textTop + namePaint.textSize * 0.85f
        wrappedLines.forEach { ln ->
            canvas.drawText(ln, rect.left + pad, textY, namePaint)
            textY += lineStep
        }

        val showProductPrice = request.prefs.showPrices && product.id !in request.hiddenPriceProductIds
        if (showProductPrice && eff.effectivePrice > 0.0) {
            val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.priceColor
                textSize = when {
                    isSingleHero -> 42f
                    compact -> 24f
                    else -> 30f
                }
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val priceY = (rect.bottom - pad - 4f).coerceAtLeast(textY + 4f)
            if (eff.hasActiveOffer) {
                val baseText = formatCurrency(eff.basePrice)
                val strikePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = pal.strikeColor
                    textSize = if (compact) 17f else 22f
                    flags = Paint.ANTI_ALIAS_FLAG or Paint.STRIKE_THRU_TEXT_FLAG
                }
                val newText = formatCurrency(eff.effectivePrice)
                canvas.drawText(newText, rect.left + pad, priceY, pricePaint)
                val strikeX = rect.left + pad + pricePaint.measureText(newText) + 12f
                if (strikeX + strikePaint.measureText(baseText) <= rect.right - pad) {
                    canvas.drawText(baseText, strikeX, priceY - 2f, strikePaint)
                }
            } else {
                canvas.drawText(formatCurrency(eff.effectivePrice), rect.left + pad, priceY, pricePaint)
            }
        }
    }

    fun shareSocialPostImages(
        context: Context,
        files: List<File>,
        captionText: String
    ) {
        if (files.isEmpty()) return
        val uris = ArrayList<Uri>(files.size).apply {
            files.forEach { f ->
                add(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f))
            }
        }
        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uris.first())
                putExtra(Intent.EXTRA_TEXT, captionText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/png"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                putExtra(Intent.EXTRA_TEXT, captionText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.social_post_share_button)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Guarda imágenes en Galería usando Scoped Storage (Android 10+, cero permisos peligrosos).
     */
    fun saveImagesToGallery(
        context: Context,
        files: List<File>
    ): Pair<Boolean, String> {
        if (files.isEmpty()) return false to "No hay imágenes para guardar."
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return false to context.getString(R.string.social_post_saved_gallery_pre_q)
        }
        val resolver = context.contentResolver
        var savedCount = 0
        files.forEachIndexed { idx, file ->
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "Kazita_${System.currentTimeMillis()}_${idx + 1}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Kazita")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@forEachIndexed
            val ok = runCatching {
                resolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            }.getOrElse {
                runCatching { resolver.delete(uri, null, null) }
                false
            }
            if (ok) savedCount++
        }
        return if (savedCount > 0) {
            true to context.getString(R.string.social_post_saved_gallery_ok)
        } else {
            false to "No se pudo guardar la imagen en Galería."
        }
    }

    fun copyCaptionToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("Kazita Publicación", text))
    }

    private suspend fun loadDownsampledBitmap(
        context: Context,
        source: String,
        maxDimPx: Int
    ): Bitmap? {
        return runCatching {
            val loader = Coil.imageLoader(context)
            val req = ImageRequest.Builder(context)
                .data(source)
                .size(maxDimPx)
                .allowHardware(false)
                .build()
            val result = loader.execute(req)
            if (result is SuccessResult) {
                (result.drawable as? BitmapDrawable)?.bitmap
            } else null
        }.getOrNull()
    }

    fun createQrCodeBitmap(
        content: String,
        sizePx: Int = 220,
        darkColor: Int = Color.BLACK,
        lightColor: Int = Color.WHITE
    ): Bitmap? = runCatching {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (matrix.get(x, y)) darkColor else lightColor)
            }
        }
        bmp
    }.getOrNull()

    private fun drawCenterCropBitmap(canvas: Canvas, bmp: Bitmap, dst: RectF) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val dstRatio = dst.width() / dst.height().coerceAtLeast(1f)
        val srcRatio = bw / bh
        val srcRect = if (srcRatio > dstRatio) {
            val targetW = bh * dstRatio
            val left = ((bw - targetW) / 2f).roundToInt()
            Rect(left, 0, left + targetW.roundToInt(), bmp.height)
        } else {
            val targetH = bw / dstRatio
            val top = ((bh - targetH) / 2f).roundToInt()
            Rect(0, top, bmp.width, top + targetH.roundToInt())
        }
        canvas.drawBitmap(bmp, srcRect, dst, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun wrapTwoLines(text: String, paint: Paint, maxW: Float): List<String> {
        if (paint.measureText(text) <= maxW) return listOf(text)
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return listOf("")
        var line1 = ""
        var idx = 0
        while (idx < words.size) {
            val candidate = if (line1.isEmpty()) words[idx] else "$line1 ${words[idx]}"
            if (paint.measureText(candidate) <= maxW) {
                line1 = candidate
                idx++
            } else break
        }
        if (line1.isEmpty()) {
            return listOf(ellipsize(text, paint, maxW))
        }
        val remaining = words.drop(idx).joinToString(" ")
        return if (remaining.isBlank()) listOf(line1) else listOf(line1, ellipsize(remaining, paint, maxW))
    }

    private fun ellipsize(text: String, paint: Paint, maxW: Float): String {
        if (maxW <= 0f || paint.measureText(text) <= maxW) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxW) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun blendColors(colorA: Int, colorB: Int, ratioB: Float): Int {
        val rA = 1f - ratioB
        val r = (Color.red(colorA) * rA + Color.red(colorB) * ratioB).roundToInt().coerceIn(0, 255)
        val g = (Color.green(colorA) * rA + Color.green(colorB) * ratioB).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(colorA) * rA + Color.blue(colorB) * ratioB).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
