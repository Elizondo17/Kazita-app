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
import com.example.data.model.MAX_SOCIAL_POST_PRODUCTS
import com.example.data.model.ProductOffer
import com.example.data.model.SocialPhotoFraming
import com.example.data.model.SocialPostFormat
import com.example.data.model.SocialPostGridSpec
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialPostTemplate
import com.example.data.model.SocialPriceTagStyle
import com.example.data.model.BrandingMode
import com.example.data.model.BrandingPlacementRect
import com.example.data.model.LogoShape
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.StoreSummary
import com.example.data.model.WatermarkCorner
import com.example.data.model.chooseWatermarkCorner
import com.example.data.model.chunkCollagePages
import com.example.data.model.computeCenterSealAnchor
import com.example.data.model.computeCollageFrame
import com.example.data.model.computePlacementRectFromPercent
import com.example.data.model.formatCurrency
import com.example.data.model.resolveCollageGridForPage
import com.example.data.model.resolveNonCollidingWatermarkRect
import com.example.data.model.resolveSocialStockBadgeText
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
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
    val promoBadgesByProductId: Map<String, String> = emptyMap(),
    val featuredPromoBanner: String = "",
    val nowMs: Long = System.currentTimeMillis(),
    val brandingConfig: StoreBrandingConfig? = null,
    val onWatermarkDisplaced: ((String) -> Unit)? = null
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
        request: SocialPostRenderRequest,
        onlyPageIndex: Int? = null
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val format = request.prefs.format()
        val pages = chunkCollagePages(
            products = request.products,
            format = format,
            chosenOption = request.prefs.gridOption(),
            maxTotal = MAX_SOCIAL_POST_PRODUCTS
        )
        if (pages.isEmpty()) return@withContext emptyList()

        val targetPageIndices = if (onlyPageIndex != null) {
            if (onlyPageIndex in pages.indices) listOf(onlyPageIndex) else listOf(0)
        } else {
            pages.indices.toList()
        }

        // Compute optimal cell size so intermediate downloaded photos match cell resolution cleanly
        val firstGrid = resolveCollageGridForPage(
            itemCount = pages.first().size,
            format = format,
            chosenOption = request.prefs.gridOption()
        )
        val approxCellPx = ((format.widthPx - 108) / firstGrid.columns.coerceAtLeast(1)).coerceIn(280, 960)

        val neededUrls = targetPageIndices
            .flatMap { idx -> pages[idx] }
            .map { it.photoUrl.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        val photoBitmaps = hashMapOf<String, Bitmap?>()
        val activeBranding = request.brandingConfig?.takeIf { it.applyToSocialPosts }
        val fallbackLogoUrl = request.store.customLogoUri.trim()
        val headerLogoUrl = activeBranding?.resolveHeaderLogoUri(fallbackLogoUrl) ?: fallbackLogoUrl
        val watermarkLogoUrl = activeBranding?.resolveWatermarkLogoUri(fallbackLogoUrl) ?: fallbackLogoUrl
        val fillerLogoUrl = activeBranding?.resolveFillerLogoUri(fallbackLogoUrl) ?: fallbackLogoUrl
        val shouldFillEmpty = activeBranding?.fillEmptyWithBrand ?: request.prefs.fillEmptyWithBrand

        var headerLogoBitmap: Bitmap? = null
        var watermarkLogoBitmap: Bitmap? = null
        var fillerLogoBitmap: Bitmap? = null
        var watermarkLogoAvgLum = 0.5
        var fillerLogoAvgLum = 0.5
        val ownedBitmaps = mutableListOf<Bitmap>()
        var qrBitmap: Bitmap? = null
        var brandFillerQrBitmap: Bitmap? = null

        suspend fun loadProcessedLogo(uri: String): Pair<Bitmap?, Double> {
            if (uri.isBlank()) return null to 0.5
            if (activeBranding == null) {
                val simple = loadDownsampledBitmap(context, uri, 240)
                if (simple != null) ownedBitmaps += simple
                return simple to 0.5
            }
            val rawPair = LogoBrandingProcessor.loadRawLogoSafely(context, uri, maxSidePx = 768)
            val rawBmp = rawPair?.first ?: loadDownsampledBitmap(context, uri, 512)
            if (rawBmp == null) return null to 0.5
            val quality = rawPair?.second ?: com.example.data.model.validateLogoQuality(rawBmp.width, rawBmp.height)
            val processed = LogoBrandingProcessor.processLogoBitmap(rawBmp, quality, activeBranding)
            if (processed.bitmap !== rawBmp && !rawBmp.isRecycled) runCatching { rawBmp.recycle() }
            ownedBitmaps += processed.bitmap
            return processed.bitmap to processed.avgLuminance
        }

        try {
            neededUrls.forEach { url ->
                photoBitmaps[url] = loadDownsampledBitmap(context, url, approxCellPx)
            }
            val loadedByUri = hashMapOf<String, Pair<Bitmap?, Double>>()
            suspend fun getCachedLogo(uri: String): Pair<Bitmap?, Double> {
                val key = uri.trim()
                if (key.isBlank()) return null to 0.5
                return loadedByUri.getOrPut(key) { loadProcessedLogo(key) }
            }
            headerLogoBitmap = getCachedLogo(headerLogoUrl).first
            getCachedLogo(watermarkLogoUrl).let {
                watermarkLogoBitmap = it.first
                watermarkLogoAvgLum = it.second
            }
            getCachedLogo(fillerLogoUrl).let {
                fillerLogoBitmap = it.first
                fillerLogoAvgLum = it.second
            }

            // QR >= 15% of 1080px image width -> 174px inside >= 192px white quiet box
            qrBitmap = if (request.prefs.includeQr && request.catalogUrl.isNotBlank()) {
                createQrCodeBitmap(
                    content = request.catalogUrl,
                    sizePx = 220,
                    darkColor = Color.parseColor("#0F172A")
                )
            } else null

            // Secondary high-contrast QR for brand filler cells if catalogUrl present
            brandFillerQrBitmap = if (shouldFillEmpty && request.catalogUrl.isNotBlank()) {
                qrBitmap ?: createQrCodeBitmap(
                    content = request.catalogUrl,
                    sizePx = 192,
                    darkColor = Color.parseColor("#0F172A")
                )
            } else null

            val stampLabel = context.getString(R.string.made_with_kazita_stamp)
            val consultanosLabel = context.getString(R.string.social_post_consultanos)

            targetPageIndices.map { pageIdx ->
                renderSinglePageBitmap(
                    request = request,
                    pageProducts = pages[pageIdx],
                    pageIndex = pageIdx,
                    totalPages = pages.size,
                    photoBitmaps = photoBitmaps,
                    logoBitmap = headerLogoBitmap,
                    watermarkLogoBitmap = watermarkLogoBitmap,
                    watermarkLogoAvgLum = watermarkLogoAvgLum,
                    fillerLogoBitmap = fillerLogoBitmap,
                    fillerLogoAvgLum = fillerLogoAvgLum,
                    qrBitmap = qrBitmap,
                    brandFillerQrBitmap = brandFillerQrBitmap,
                    stampLabel = stampLabel,
                    consultanosLabel = consultanosLabel
                )
            }
        } finally {
            photoBitmaps.values.forEach { bmp ->
                if (bmp != null && !bmp.isRecycled) runCatching { bmp.recycle() }
            }
            ownedBitmaps.distinct().forEach { bmp ->
                if (!bmp.isRecycled) runCatching { bmp.recycle() }
            }
            if (qrBitmap != null && !qrBitmap.isRecycled) runCatching { qrBitmap.recycle() }
            if (brandFillerQrBitmap != null && brandFillerQrBitmap !== qrBitmap && !brandFillerQrBitmap.isRecycled) {
                runCatching { brandFillerQrBitmap.recycle() }
            }
        }
    }

    suspend fun generateSocialPostFiles(
        context: Context,
        request: SocialPostRenderRequest,
        onlyPageIndex: Int? = null
    ): List<File> = withContext(Dispatchers.IO) {
        val bitmaps = generateSocialPostBitmaps(context, request, onlyPageIndex = onlyPageIndex)
        val outDir = File(context.cacheDir, "social_posts").apply { mkdirs() }
        outDir.listFiles()?.forEach { old -> runCatching { old.delete() } }

        val stamp = System.currentTimeMillis()
        bitmaps.mapIndexed { idx, bmp ->
            val partNum = (onlyPageIndex ?: idx) + 1
            val file = File(outDir, "kazita_post_${stamp}_${partNum}.png")
            try {
                FileOutputStream(file).use { fos ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
            } finally {
                if (!bmp.isRecycled) runCatching { bmp.recycle() }
            }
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
        watermarkLogoBitmap: Bitmap?,
        watermarkLogoAvgLum: Double,
        fillerLogoBitmap: Bitmap?,
        fillerLogoAvgLum: Double,
        qrBitmap: Bitmap?,
        brandFillerQrBitmap: Bitmap?,
        stampLabel: String,
        consultanosLabel: String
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
        val marginH = 44f
        val topSafe = if (format == SocialPostFormat.STORY_9_16) 96f else 42f
        val bottomSafe = if (format == SocialPostFormat.STORY_9_16) 104f else 42f
        val contentWidth = w - marginH * 2f

        // 2. Existing Header section (preserved)
        var cursorY = topSafe
        val headerRowHeight = 76f
        val avatarSize = 68f
        val cleanStoreName = request.store.name.trim().ifBlank { "Kazita" }

        val activeBranding = request.brandingConfig?.takeIf { it.applyToSocialPosts }
        val avatarRect = RectF(marginH, cursorY, marginH + avatarSize, cursorY + avatarSize)
        if (activeBranding != null && activeBranding.applyShapeToHeader && logoBitmap != null && !logoBitmap.isRecycled) {
            val headerShape = activeBranding.shape
            val headerLum = LogoBrandingProcessor.calculateBitmapLuminance(bmp, avatarRect)
            LogoBrandingProcessor.drawBrandedMark(
                canvas = canvas,
                rect = avatarRect,
                config = activeBranding.copy(
                    modeRaw = BrandingMode.LOGO.name,
                    opacityPercent = 100f
                ),
                logoBitmap = logoBitmap,
                storeName = cleanStoreName,
                storePrimaryColor = request.store.primaryColorHex.toInt(),
                storeAccentColor = request.store.accentColorHex.toInt(),
                zoneLuminance = headerLum,
                logoAvgLuminance = watermarkLogoAvgLum,
                overrideOpacity = 1f,
                overrideShape = headerShape,
                forceLogoOnly = true
            )
        } else if (logoBitmap != null && !logoBitmap.isRecycled) {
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
            val headerPath = if (activeBranding != null && activeBranding.applyShapeToHeader && activeBranding.shape != LogoShape.NONE) {
                LogoBrandingProcessor.buildShapePath(activeBranding.shape, avatarRect)
            } else {
                Path().apply { addRoundRect(avatarRect, 18f, 18f, Path.Direction.CW) }
            }
            canvas.drawPath(headerPath, avPaint)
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
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.badgeOfferBg }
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

        cursorY += headerRowHeight + 12f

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
            cursorY += 34f
        }

        val featuredPromoBanner = request.featuredPromoBanner.trim()
        if (featuredPromoBanner.isNotBlank()) {
            val bannerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bannerRect = RectF(marginH, cursorY + 2f, w - marginH, cursorY + 40f)
            val bannerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F766E")
            }
            canvas.drawRoundRect(bannerRect, 14f, 14f, bannerBg)
            canvas.drawText(
                ellipsize("🔥 $featuredPromoBanner", bannerTextPaint, bannerRect.width() - 28f),
                bannerRect.left + 14f,
                bannerRect.centerY() + 7f,
                bannerTextPaint
            )
            cursorY += 46f
        }

        // 3. Reserve existing Footer height (adjusted cleanly for >= 15% QR and H6 stamp)
        val promoCodeNote = request.prefs.promoCodeNote.trim()
        val promoBannerHeight = if (promoCodeNote.isNotBlank()) 52f else 0f
        val showKazitaStamp = !request.store.kazitaBrandHidden
        val footerHeight = if (qrBitmap != null) 216f else if (showKazitaStamp) 158f else 132f
        val footerTop = h - bottomSafe - footerHeight
        val gridTop = cursorY + 8f
        val gridBottom = footerTop - promoBannerHeight - 16f

        // 4. H1-H5 Tight Collage Grid centered between header & footer
        val availGridH = (gridBottom - gridTop).coerceAtLeast(240f)
        val spec = resolveCollageGridForPage(
            itemCount = pageProducts.size,
            format = format,
            chosenOption = request.prefs.gridOption()
        )
        val frame = computeCollageFrame(
            availWidth = contentWidth,
            availHeight = availGridH,
            cols = spec.columns,
            rows = spec.rows
        )
        val collageLeft = marginH + frame.left
        val collageTop = gridTop + frame.top
        val collageRect = RectF(
            collageLeft,
            collageTop,
            collageLeft + frame.width,
            collageTop + frame.height
        )

        drawCollageBlock(
            canvas = canvas,
            collageRect = collageRect,
            spec = spec,
            cellW = frame.cellWidth,
            cellH = frame.cellHeight,
            pageProducts = pageProducts,
            request = request,
            pal = pal,
            cleanStoreName = cleanStoreName,
            photoBitmaps = photoBitmaps,
            watermarkLogoBitmap = watermarkLogoBitmap,
            watermarkLogoAvgLum = watermarkLogoAvgLum,
            fillerLogoBitmap = fillerLogoBitmap,
            fillerLogoAvgLum = fillerLogoAvgLum,
            brandFillerQrBitmap = brandFillerQrBitmap,
            consultanosLabel = consultanosLabel,
            pageBitmapForSampling = bmp
        )

        // 5. Optional discount code strip above footer (preserved)
        if (promoCodeNote.isNotBlank()) {
            val stripTop = footerTop - promoBannerHeight - 6f
            val stripRect = RectF(marginH, stripTop, w - marginH, stripTop + promoBannerHeight - 8f)
            val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.badgeOfferBg }
            canvas.drawRoundRect(stripRect, 16f, 16f, stripPaint)
            val stripTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pal.badgeOfferText
                textSize = 22f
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

        // 6. Existing Footer CTA + phone + link + >=15% QR + H6 stamp
        val footerRect = RectF(marginH, footerTop, w - marginH, footerTop + footerHeight)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.footerBg }
        canvas.drawRoundRect(footerRect, 24f, 24f, footerPaint)

        // >= 15% of 1080px image width => qrDrawBox >= 166px (plus 8px quiet-zone pad => 182px white box)
        val qrWhiteBoxSize = if (qrBitmap != null) max(180f, w * 0.168f) else 0f
        val footerTextMaxW = footerRect.width() - 52f - (if (qrBitmap != null) qrWhiteBoxSize + 24f else 0f)
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pal.footerText
            textSize = if (qrBitmap != null) 28f else 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaFooterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, Color.red(pal.footerText), Color.green(pal.footerText), Color.blue(pal.footerText))
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val ctaText = request.prefs.ctaText.trim().ifBlank { "Consultá por WhatsApp 📲" }
        var fy = footerRect.top + (if (qrBitmap != null) 50f else 44f)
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

        if (qrBitmap != null && !qrBitmap.isRecycled) {
            val qrBgRect = RectF(
                footerRect.right - 18f - qrWhiteBoxSize,
                footerRect.centerY() - qrWhiteBoxSize / 2f,
                footerRect.right - 18f,
                footerRect.centerY() + qrWhiteBoxSize / 2f
            )
            val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(qrBgRect, 14f, 14f, whitePaint)
            val qrPad = 8f
            val qrDrawRect = RectF(
                qrBgRect.left + qrPad,
                qrBgRect.top + qrPad,
                qrBgRect.right - qrPad,
                qrBgRect.bottom - qrPad
            )
            canvas.drawBitmap(qrBitmap, null, qrDrawRect, Paint(Paint.FILTER_BITMAP_FLAG))
        }

        // H6: "Hecho con Kazita" stamp in the footer corner opposite the QR (~9% width, 80% opacity)
        if (showKazitaStamp) {
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(204, Color.red(pal.footerText), Color.green(pal.footerText), Color.blue(pal.footerText))
                textSize = 13.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val targetStampW = w * 0.092f // ~99px (~9% of 1080px)
            while (badgeTextPaint.measureText(stampLabel) > targetStampW && badgeTextPaint.textSize > 10f) {
                badgeTextPaint.textSize -= 0.5f
            }
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(38, Color.red(pal.footerText), Color.green(pal.footerText), Color.blue(pal.footerText))
            }
            val textW = badgeTextPaint.measureText(stampLabel)
            val pillW = textW + 18f
            val pillH = 24f
            // QR is on bottom-right when present, so place stamp cleanly in bottom-left opposite QR
            val stampLeft = footerRect.left + 24f
            val stampBottom = footerRect.bottom - 14f
            val stampRect = RectF(stampLeft, stampBottom - pillH, stampLeft + pillW, stampBottom)
            canvas.drawRoundRect(stampRect, 8f, 8f, badgeBgPaint)
            canvas.drawText(
                stampLabel,
                stampRect.left + 9f,
                stampRect.centerY() + badgeTextPaint.textSize * 0.34f,
                badgeTextPaint
            )
        }

        return bmp
    }

    private fun drawCollageBlock(
        canvas: Canvas,
        collageRect: RectF,
        spec: SocialPostGridSpec,
        cellW: Float,
        cellH: Float,
        pageProducts: List<KazitaProduct>,
        request: SocialPostRenderRequest,
        pal: TemplatePalette,
        cleanStoreName: String,
        photoBitmaps: Map<String, Bitmap?>,
        watermarkLogoBitmap: Bitmap?,
        watermarkLogoAvgLum: Double,
        fillerLogoBitmap: Bitmap?,
        fillerLogoAvgLum: Double,
        brandFillerQrBitmap: Bitmap?,
        consultanosLabel: String,
        pageBitmapForSampling: Bitmap
    ) {
        val activeBranding = request.brandingConfig?.takeIf { it.applyToSocialPosts }
        val shouldFillEmpty = activeBranding?.fillEmptyWithBrand ?: request.prefs.fillEmptyWithBrand
        val outerRadius = 24f
        val dividerColor = Color.parseColor("#111827")
        val dividerWidth = 2.5f
        val outerClip = Path().apply {
            addRoundRect(collageRect, outerRadius, outerRadius, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(outerClip)

        // Base neutral background inside collage frame
        canvas.drawRect(collageRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.cardBg })

        val totalSlots = spec.columns * spec.rows
        val count = pageProducts.size.coerceAtMost(totalSlots)
        var lastAutoLightLogo: Boolean? = null

        // Draw occupied product cells
        for (idx in 0 until count) {
            val col = idx % spec.columns
            val row = idx / spec.columns
            val cellRect = RectF(
                collageRect.left + col * cellW,
                collageRect.top + row * cellH,
                collageRect.left + (col + 1) * cellW,
                collageRect.top + (row + 1) * cellH
            )
            val prod = pageProducts[idx]
            lastAutoLightLogo = drawCollageProductCell(
                canvas = canvas,
                cellRect = cellRect,
                product = prod,
                request = request,
                pal = pal,
                cleanStoreName = cleanStoreName,
                photoBitmap = photoBitmaps[prod.photoUrl.trim()],
                logoBitmap = watermarkLogoBitmap,
                logoAvgLum = watermarkLogoAvgLum,
                previousAutoLightLogo = lastAutoLightLogo,
                compact = spec.columns >= 3 || spec.rows >= 3
            )
        }

        // Draw leftover/empty slots on ANY page
        if (count < totalSlots) {
            val firstEmptyRow = count / spec.columns
            val firstEmptyCol = count % spec.columns

            if (shouldFillEmpty) {
                // If partial row has trailing empty cells, merge those into one brand cell
                if (firstEmptyCol > 0 && firstEmptyRow < spec.rows) {
                    val partialRowBrandRect = RectF(
                        collageRect.left + firstEmptyCol * cellW,
                        collageRect.top + firstEmptyRow * cellH,
                        collageRect.right,
                        collageRect.top + (firstEmptyRow + 1) * cellH
                    )
                    drawBrandFillerCell(
                        canvas = canvas,
                        rect = partialRowBrandRect,
                        request = request,
                        cleanStoreName = cleanStoreName,
                        logoBitmap = fillerLogoBitmap,
                        qrBitmap = brandFillerQrBitmap,
                        consultanosLabel = consultanosLabel,
                        fillerLogoAvgLum = fillerLogoAvgLum
                    )
                    val nextRow = firstEmptyRow + 1
                    if (nextRow < spec.rows) {
                        val bottomRowsRect = RectF(
                            collageRect.left,
                            collageRect.top + nextRow * cellH,
                            collageRect.right,
                            collageRect.bottom
                        )
                        drawBrandFillerCell(
                            canvas = canvas,
                            rect = bottomRowsRect,
                            request = request,
                            cleanStoreName = cleanStoreName,
                            logoBitmap = fillerLogoBitmap,
                            qrBitmap = brandFillerQrBitmap,
                            consultanosLabel = consultanosLabel,
                            fillerLogoAvgLum = fillerLogoAvgLum
                        )
                    }
                } else {
                    val fullEmptyRect = RectF(
                        collageRect.left,
                        collageRect.top + firstEmptyRow * cellH,
                        collageRect.right,
                        collageRect.bottom
                    )
                    drawBrandFillerCell(
                        canvas = canvas,
                        rect = fullEmptyRect,
                        request = request,
                        cleanStoreName = cleanStoreName,
                        logoBitmap = fillerLogoBitmap,
                        qrBitmap = brandFillerQrBitmap,
                        consultanosLabel = consultanosLabel,
                        fillerLogoAvgLum = fillerLogoAvgLum
                    )
                }
            } else {
                val emptyBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = blendColors(request.store.primaryColorHex.toInt(), pal.cardBg, 0.90f)
                }
                for (idx in count until totalSlots) {
                    val col = idx % spec.columns
                    val row = idx / spec.columns
                    val emptyRect = RectF(
                        collageRect.left + col * cellW,
                        collageRect.top + row * cellH,
                        collageRect.left + (col + 1) * cellW,
                        collageRect.top + (row + 1) * cellH
                    )
                    canvas.drawRect(emptyRect, emptyBg)
                }
            }
        }

        // H5 Optional subtle diagonal tiled watermark across collage
        if (request.prefs.diagonalWatermark) {
            drawDiagonalWatermarkPattern(canvas, collageRect, cleanStoreName)
        }

        // Thin dark divider lines (2.5 px) between cells (skipping interior dividers of merged brand blocks)
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dividerColor
            strokeWidth = dividerWidth
            style = Paint.Style.STROKE
        }
        for (r in 0 until spec.rows) {
            val rowTop = collageRect.top + r * cellH
            val rowBottom = collageRect.top + (r + 1) * cellH
            val occupiedInRow = ((count - r * spec.columns).coerceIn(0, spec.columns))
            val isMergedEmptyRow = shouldFillEmpty && occupiedInRow == 0

            if (r > 0) {
                val prevRowOccupied = ((count - (r - 1) * spec.columns).coerceIn(0, spec.columns))
                val prevWasMergedEmpty = shouldFillEmpty && prevRowOccupied == 0
                if (!(isMergedEmptyRow && prevWasMergedEmpty)) {
                    canvas.drawLine(collageRect.left, rowTop, collageRect.right, rowTop, divPaint)
                }
            }
            if (!isMergedEmptyRow) {
                val maxDivCol = if (shouldFillEmpty && occupiedInRow in 1 until spec.columns) {
                    occupiedInRow
                } else {
                    spec.columns - 1
                }
                for (c in 1..maxDivCol) {
                    if (c < spec.columns) {
                        val x = collageRect.left + c * cellW
                        canvas.drawLine(x, rowTop, x, rowBottom, divPaint)
                    }
                }
            }
        }

        // Center seal overlay across collage intersection when enabled
        if (activeBranding != null && activeBranding.isCenterSealActive()) {
            val (anchorX, anchorY) = computeCenterSealAnchor(
                collageRect = BrandingPlacementRect(collageRect.left, collageRect.top, collageRect.right, collageRect.bottom),
                cols = spec.columns,
                rows = spec.rows,
                sealXPercent = activeBranding.centerSealXPercent,
                sealYPercent = activeBranding.centerSealYPercent
            )
            val sealW = (collageRect.width() * (activeBranding.centerSealSizePercent / 100f)).coerceIn(48f, collageRect.width() * 0.45f)
            val sealH = if (activeBranding.shape == LogoShape.CIRCLE || activeBranding.shape == LogoShape.ROUNDED_SQUARE || activeBranding.shape == LogoShape.HEXAGON) {
                sealW
            } else {
                sealW * 0.78f
            }
            val sealRect = RectF(
                (anchorX - sealW / 2f).coerceIn(collageRect.left + 8f, (collageRect.right - 8f - sealW).coerceAtLeast(collageRect.left + 8f)),
                (anchorY - sealH / 2f).coerceIn(collageRect.top + 8f, (collageRect.bottom - 8f - sealH).coerceAtLeast(collageRect.top + 8f)),
                0f,
                0f
            ).apply {
                right = left + sealW
                bottom = top + sealH
            }
            val zoneLum = LogoBrandingProcessor.calculateBitmapLuminance(pageBitmapForSampling, sealRect)
            LogoBrandingProcessor.drawBrandedMark(
                canvas = canvas,
                rect = sealRect,
                config = activeBranding,
                logoBitmap = watermarkLogoBitmap,
                storeName = cleanStoreName,
                storePrimaryColor = request.store.primaryColorHex.toInt(),
                storeAccentColor = request.store.accentColorHex.toInt(),
                zoneLuminance = zoneLum,
                previousAutoLightLogo = lastAutoLightLogo,
                logoAvgLuminance = watermarkLogoAvgLum
            )
        }

        canvas.restore()

        // Outer rounded border stroke around the collage only
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dividerColor
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        canvas.drawRoundRect(collageRect, outerRadius, outerRadius, outerBorderPaint)
    }

    private fun drawCollageProductCell(
        canvas: Canvas,
        cellRect: RectF,
        product: KazitaProduct,
        request: SocialPostRenderRequest,
        pal: TemplatePalette,
        cleanStoreName: String,
        photoBitmap: Bitmap?,
        logoBitmap: Bitmap?,
        logoAvgLum: Double,
        previousAutoLightLogo: Boolean?,
        compact: Boolean
    ): Boolean? {
        val storePrimary = request.store.primaryColorHex.toInt()
        val storeAccent = request.store.accentColorHex.toInt()
        val minSide = min(cellRect.width(), cellRect.height())

        canvas.save()
        canvas.clipRect(cellRect)

        // 1. Photo (FILL centerCrop or FIT enter with tinted backdrop) or placeholder monogram
        if (photoBitmap != null && !photoBitmap.isRecycled) {
            if (request.prefs.photoFraming() == SocialPhotoFraming.FIT) {
                val softBackdrop = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = blendColors(storePrimary, Color.WHITE, 0.88f)
                }
                canvas.drawRect(cellRect, softBackdrop)
                drawFitCenterBitmap(canvas, photoBitmap, cellRect)
            } else {
                drawCenterCropBitmap(canvas, photoBitmap, cellRect)
            }
        } else {
            val tintTop = blendColors(storePrimary, Color.WHITE, 0.68f)
            val tintBottom = blendColors(storePrimary, Color.WHITE, 0.86f)
            val placeholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cellRect.left, cellRect.top, cellRect.right, cellRect.bottom,
                    tintTop, tintBottom, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(cellRect, placeholderPaint)
            val letter = product.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
            val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = storePrimary
                textSize = minSide * 0.36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                letter,
                cellRect.centerX(),
                cellRect.centerY() + (letterPaint.textSize * 0.28f),
                letterPaint
            )
        }

        // Out-of-stock subtle dimming overlay
        if (product.stock <= 0) {
            canvas.drawRect(cellRect, Paint().apply { color = Color.argb(115, 0, 0, 0) })
        }

        val eff = product.resolveEffectivePriceWithOverride(
            overrideOffer = request.offerOverrides[product.id],
            nowMs = request.nowMs
        )
        val showProductPrice = request.prefs.showPrices &&
            product.id !in request.hiddenPriceProductIds &&
            eff.effectivePrice > 0.0
        val showName = request.prefs.showNames && product.name.isNotBlank()
        val stockText = resolveSocialStockBadgeText(product, request.prefs.stockDisplay())

        // 2. Bottom dark gradient (transparent -> 62% black) when name or price tag is shown
        if (showName || showProductPrice) {
            val gradTop = cellRect.top + cellRect.height() * 0.50f
            val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cellRect.left, gradTop, cellRect.left, cellRect.bottom,
                    Color.TRANSPARENT, Color.argb(165, 0, 0, 0), Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(cellRect.left, gradTop, cellRect.right, cellRect.bottom, gradPaint)
        }

        val edgePad = (minSide * 0.045f).coerceIn(8f, 16f)

        // 3. Top-left Stock Ribbon (never numeric count) & optional Promo Badge
        var stockPillBottom = cellRect.top + edgePad
        var hasTopLeftBadge = false
        if (!stockText.isNullOrBlank()) {
            hasTopLeftBadge = true
            val isAgotado = stockText.equals("Agotado", ignoreCase = true)
            val isLast = stockText.contains("Últimas", ignoreCase = true)
            val isPreOrder = stockText.contains("encargo", ignoreCase = true)
            val bgColor = when {
                isAgotado -> Color.parseColor("#DC2626")
                isLast -> Color.parseColor("#F59E0B")
                isPreOrder -> Color.parseColor("#0F766E")
                else -> Color.parseColor("#065F46")
            }
            val fgColor = Color.WHITE
            val stockTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fgColor
                textSize = (minSide * 0.056f).coerceIn(13f, 22f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val maxW = cellRect.width() * 0.56f
            val clipped = ellipsize(stockText, stockTextPaint, maxW - 18f)
            val pillW = (stockTextPaint.measureText(clipped) + 18f).coerceAtMost(maxW)
            val pillH = stockTextPaint.textSize + 12f
            val stockRect = RectF(
                cellRect.left + edgePad,
                cellRect.top + edgePad,
                cellRect.left + edgePad + pillW,
                cellRect.top + edgePad + pillH
            )
            canvas.drawRoundRect(stockRect, 9f, 9f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
            canvas.drawText(
                clipped,
                stockRect.left + 9f,
                stockRect.centerY() + stockTextPaint.textSize * 0.34f,
                stockTextPaint
            )
            stockPillBottom = stockRect.bottom
        }

        val promoBadge = request.promoBadgesByProductId[product.id]?.trim().orEmpty()
        if (promoBadge.isNotBlank()) {
            val promoTop = if (hasTopLeftBadge) stockPillBottom + 6f else cellRect.top + edgePad
            hasTopLeftBadge = true
            val promoTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = (minSide * 0.058f).coerceIn(13f, 22f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val maxW = cellRect.width() * 0.58f
            val clippedPromo = ellipsize(promoBadge, promoTextPaint, maxW - 18f)
            val pillW = (promoTextPaint.measureText(clippedPromo) + 18f).coerceAtMost(maxW)
            val pillH = promoTextPaint.textSize + 12f
            val promoRect = RectF(
                cellRect.left + edgePad,
                promoTop,
                cellRect.left + edgePad + pillW,
                promoTop + pillH
            )
            canvas.drawRoundRect(promoRect, 9f, 9f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F766E") })
            canvas.drawText(
                clippedPromo,
                promoRect.left + 9f,
                promoRect.centerY() + promoTextPaint.textSize * 0.34f,
                promoTextPaint
            )
            stockPillBottom = promoRect.bottom
        }

        // 4. Top-right Offer % badge (if offer active)
        var offerBadgeBottom = cellRect.top + edgePad
        if (eff.hasActiveOffer) {
            val sealText = "-${eff.discountPercent}%"
            val sealTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = (minSide * 0.068f).coerceIn(15f, 26f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val sealW = (sealTextPaint.measureText(sealText) + 20f).coerceAtMost(cellRect.width() * 0.42f)
            val sealH = sealTextPaint.textSize + 12f
            val sealRect = RectF(
                cellRect.right - edgePad - sealW,
                cellRect.top + edgePad,
                cellRect.right - edgePad,
                cellRect.top + edgePad + sealH
            )
            val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#DC2626")
                setShadowLayer(4f, 0f, 2f, Color.argb(90, 0, 0, 0))
            }
            canvas.drawRoundRect(sealRect, 10f, 10f, sealPaint)
            canvas.drawText(
                sealText,
                sealRect.centerX(),
                sealRect.centerY() + sealTextPaint.textSize * 0.35f,
                sealTextPaint
            )
            offerBadgeBottom = sealRect.bottom
        }

        // 5. H2 Bottom-right Price Tag inside cell (3 styles + offer strikethrough)
        var priceReserveLeft = cellRect.right - edgePad
        if (showProductPrice) {
            priceReserveLeft = drawPriceTagInCell(
                canvas = canvas,
                cellRect = cellRect,
                edgePad = edgePad,
                minSide = minSide,
                effectivePrice = eff.effectivePrice,
                basePrice = eff.basePrice,
                hasOffer = eff.hasActiveOffer,
                style = request.prefs.priceTagStyle(),
                regularBgColor = if (storeAccent == 0) Color.parseColor("#EA580C") else storeAccent,
                offerBgColor = Color.parseColor("#DC2626")
            )
        }

        // 6. H2 Bottom-left white Product Name (1-2 lines, shadow, optional)
        if (showName) {
            val nameMaxW = (priceReserveLeft - (cellRect.left + edgePad) - 8f).coerceAtLeast(cellRect.width() * 0.42f)
            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = when {
                    minSide >= 650f -> 30f
                    compact -> (minSide * 0.072f).coerceIn(15f, 22f)
                    else -> (minSide * 0.068f).coerceIn(18f, 26f)
                }
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setShadowLayer(5f, 0f, 2f, Color.argb(200, 0, 0, 0))
            }
            val lines = wrapTwoLines(product.name.trim(), namePaint, nameMaxW)
            val lineStep = namePaint.textSize * 1.15f
            val totalTextH = lines.size * lineStep
            var lineY = cellRect.bottom - edgePad - totalTextH + namePaint.textSize * 0.85f
            lines.forEach { ln ->
                canvas.drawText(ln, cellRect.left + edgePad, lineY, namePaint)
                lineY += lineStep
            }
        }

        // 6b. Compact variant indicators (sizes & color dots, never exact stock quantities)
        if (product.hasVariants && product.variantAttributes.isNotEmpty()) {
            val sizeAttr = product.variantAttributes.firstOrNull {
                it.name.equals("Talle", ignoreCase = true) || it.name.contains("talle", ignoreCase = true)
            }
            val colorAttr = product.variantAttributes.firstOrNull {
                it.name.equals("Color", ignoreCase = true) || it.name.contains("color", ignoreCase = true)
            }
            val badgeTextSize = if (compact) 11f else (minSide * 0.036f).coerceIn(12f, 16f)
            var pillY = cellRect.top + edgePad + badgeTextSize * 0.6f
            val pillXStart = cellRect.left + edgePad
            if (sizeAttr != null && sizeAttr.values.isNotEmpty()) {
                val sizeLabel = sizeAttr.values.take(6).joinToString(" · ")
                val szPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = badgeTextSize
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val szW = szPaint.measureText(sizeLabel) + 14f
                val szRect = RectF(pillXStart, pillY - badgeTextSize, pillXStart + szW.coerceAtMost(cellRect.width() * 0.65f), pillY + 6f)
                val szBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(155, 15, 23, 42) }
                canvas.drawRoundRect(szRect, 8f, 8f, szBg)
                canvas.drawText(ellipsize(sizeLabel, szPaint, szRect.width() - 12f), szRect.left + 7f, szRect.bottom - 5f, szPaint)
                pillY = szRect.bottom + badgeTextSize * 0.9f
            }
            if (colorAttr != null && colorAttr.values.isNotEmpty()) {
                val dotRadius = (badgeTextSize * 0.45f).coerceIn(5f, 8f)
                var dotX = pillXStart + dotRadius
                colorAttr.values.take(6).forEach { colorName ->
                    val hex = com.example.data.model.ProductVariantMath.resolveVariantColorHex(colorName)
                    if (hex != null) {
                        val parsed = runCatching { Color.parseColor(hex) }.getOrNull()
                        if (parsed != null) {
                            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = parsed }
                            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = Color.WHITE
                                style = Paint.Style.STROKE
                                strokeWidth = 1.6f
                            }
                            canvas.drawCircle(dotX, pillY, dotRadius, dotPaint)
                            canvas.drawCircle(dotX, pillY, dotRadius, ringPaint)
                            dotX += dotRadius * 2f + 5f
                        }
                    }
                }
            }
        }

        // 7. Per-cell anti-theft watermark (new StoreBrandingConfig or legacy fallback)
        var nextAutoLightLogo = previousAutoLightLogo
        val activeBranding = request.brandingConfig?.takeIf { it.applyToSocialPosts }
        if (activeBranding != null) {
            if (activeBranding.isPerPhotoActive()) {
                val wmW = (cellRect.width() * (activeBranding.sizePercent / 100f))
                    .coerceIn(24f, cellRect.width() * 0.45f)
                val wmH = if (activeBranding.shape == LogoShape.CIRCLE || activeBranding.shape == LogoShape.ROUNDED_SQUARE || activeBranding.shape == LogoShape.HEXAGON) {
                    wmW
                } else {
                    (wmW * 0.72f).coerceAtLeast(20f)
                }
                val cellContainer = BrandingPlacementRect(cellRect.left, cellRect.top, cellRect.right, cellRect.bottom)
                val desired = computePlacementRectFromPercent(
                    container = cellContainer,
                    posXPercent = activeBranding.posXPercent,
                    posYPercent = activeBranding.posYPercent,
                    widthPx = wmW,
                    heightPx = wmH,
                    edgePad = edgePad
                )
                val obstacles = buildList {
                    if (hasTopLeftBadge) {
                        add(BrandingPlacementRect(cellRect.left + edgePad, cellRect.top + edgePad, cellRect.left + cellRect.width() * 0.58f, stockPillBottom))
                    }
                    if (eff.hasActiveOffer) {
                        add(BrandingPlacementRect(cellRect.right - cellRect.width() * 0.44f, cellRect.top + edgePad, cellRect.right - edgePad, offerBadgeBottom))
                    }
                    if (showProductPrice) {
                        add(BrandingPlacementRect(priceReserveLeft, cellRect.bottom - edgePad - minSide * 0.24f, cellRect.right - edgePad, cellRect.bottom - edgePad))
                    }
                    if (showName) {
                        add(BrandingPlacementRect(cellRect.left + edgePad, cellRect.bottom - edgePad - minSide * 0.20f, priceReserveLeft, cellRect.bottom - edgePad))
                    }
                }
                val resolved = resolveNonCollidingWatermarkRect(desired, cellContainer, obstacles, edgePad)
                if (resolved.wasDisplaced && resolved.displacementReason.isNotBlank()) {
                    request.onWatermarkDisplaced?.invoke(resolved.displacementReason)
                }
                val wmRect = RectF(resolved.rect.left, resolved.rect.top, resolved.rect.right, resolved.rect.bottom)
                val zoneLum = if (photoBitmap != null && !photoBitmap.isRecycled) {
                    val relZone = RectF(
                        ((wmRect.left - cellRect.left) / cellRect.width().coerceAtLeast(1f)) * photoBitmap.width,
                        ((wmRect.top - cellRect.top) / cellRect.height().coerceAtLeast(1f)) * photoBitmap.height,
                        ((wmRect.right - cellRect.left) / cellRect.width().coerceAtLeast(1f)) * photoBitmap.width,
                        ((wmRect.bottom - cellRect.top) / cellRect.height().coerceAtLeast(1f)) * photoBitmap.height
                    )
                    LogoBrandingProcessor.calculateBitmapLuminance(photoBitmap, relZone)
                } else 0.72
                nextAutoLightLogo = LogoBrandingProcessor.drawBrandedMark(
                    canvas = canvas,
                    rect = wmRect,
                    config = activeBranding,
                    logoBitmap = logoBitmap,
                    storeName = cleanStoreName,
                    storePrimaryColor = storePrimary,
                    storeAccentColor = storeAccent,
                    zoneLuminance = zoneLum,
                    previousAutoLightLogo = previousAutoLightLogo,
                    logoAvgLuminance = logoAvgLum
                )
            }
        } else if (request.prefs.watermarkEnabled) {
            val corner = chooseWatermarkCorner(
                hasStockTopLeft = hasTopLeftBadge,
                hasOfferTopRight = eff.hasActiveOffer,
                hasPriceBottomRight = showProductPrice,
                hasNameBottom = showName
            )
            drawCellWatermark(
                canvas = canvas,
                cellRect = cellRect,
                edgePad = edgePad,
                corner = corner,
                fraction = request.prefs.watermarkSize().widthFraction,
                opacity = request.prefs.clampedWatermarkOpacity(),
                logoBitmap = logoBitmap,
                storeName = cleanStoreName,
                topLeftOccupiedBottom = stockPillBottom,
                topRightOccupiedBottom = offerBadgeBottom
            )
        }

        canvas.restore()
        return nextAutoLightLogo
    }

    /**
     * Draws one of 3 price tag styles in the bottom-right of a collage cell and returns the tag's left X edge.
     */
    private fun drawPriceTagInCell(
        canvas: Canvas,
        cellRect: RectF,
        edgePad: Float,
        minSide: Float,
        effectivePrice: Double,
        basePrice: Double,
        hasOffer: Boolean,
        style: SocialPriceTagStyle,
        regularBgColor: Int,
        offerBgColor: Int
    ): Float {
        val priceText = formatCurrency(effectivePrice)
        val strikeText = if (hasOffer) formatCurrency(basePrice) else ""
        val bgColor = if (hasOffer) offerBgColor else regularBgColor

        val priceTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (minSide * 0.084f).coerceIn(17f, 34f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val strikePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 255, 240, 240)
            textSize = (priceTextPaint.textSize * 0.62f).coerceIn(11f, 20f)
            flags = Paint.ANTI_ALIAS_FLAG or Paint.STRIKE_THRU_TEXT_FLAG
            textAlign = Paint.Align.CENTER
        }

        val maxBadgeW = cellRect.width() * 0.60f
        while (priceTextPaint.measureText(priceText) > maxBadgeW - 28f && priceTextPaint.textSize > 13f) {
            priceTextPaint.textSize -= 1f
        }
        val priceTextW = priceTextPaint.measureText(priceText)
        val strikeW = if (hasOffer) strikePaint.measureText(strikeText) else 0f
        val contentW = max(priceTextW, strikeW)
        val extraTopH = if (hasOffer) strikePaint.textSize + 3f else 0f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            setShadowLayer(6f, 0f, 2f, Color.argb(120, 0, 0, 0))
        }

        return when (style) {
            SocialPriceTagStyle.TAG -> {
                val notchW = (priceTextPaint.textSize * 0.65f).coerceIn(12f, 22f)
                val boxW = (contentW + notchW + 22f).coerceAtMost(maxBadgeW)
                val boxH = priceTextPaint.textSize + extraTopH + 18f
                val tagRect = RectF(
                    cellRect.right - edgePad - boxW,
                    cellRect.bottom - edgePad - boxH,
                    cellRect.right - edgePad,
                    cellRect.bottom - edgePad
                )
                val r = 10f
                val path = Path().apply {
                    moveTo(tagRect.left, tagRect.centerY())
                    lineTo(tagRect.left + notchW, tagRect.top)
                    lineTo(tagRect.right - r, tagRect.top)
                    quadTo(tagRect.right, tagRect.top, tagRect.right, tagRect.top + r)
                    lineTo(tagRect.right, tagRect.bottom - r)
                    quadTo(tagRect.right, tagRect.bottom, tagRect.right - r, tagRect.bottom)
                    lineTo(tagRect.left + notchW, tagRect.bottom)
                    close()
                }
                canvas.drawPath(path, bgPaint)
                // Tag punched hole
                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 255, 255, 255) }
                canvas.drawCircle(
                    tagRect.left + notchW * 0.68f,
                    tagRect.centerY(),
                    (boxH * 0.11f).coerceIn(3f, 5.5f),
                    holePaint
                )
                val textCenterX = tagRect.left + notchW + (tagRect.width() - notchW) / 2f
                if (hasOffer) {
                    canvas.drawText(strikeText, textCenterX, tagRect.top + strikePaint.textSize + 6f, strikePaint)
                    canvas.drawText(priceText, textCenterX, tagRect.bottom - 9f, priceTextPaint)
                } else {
                    canvas.drawText(priceText, textCenterX, tagRect.centerY() + priceTextPaint.textSize * 0.35f, priceTextPaint)
                }
                tagRect.left
            }

            SocialPriceTagStyle.PILL -> {
                val boxW = (contentW + 26f).coerceAtMost(maxBadgeW)
                val boxH = priceTextPaint.textSize + extraTopH + 18f
                val pillRect = RectF(
                    cellRect.right - edgePad - boxW,
                    cellRect.bottom - edgePad - boxH,
                    cellRect.right - edgePad,
                    cellRect.bottom - edgePad
                )
                canvas.drawRoundRect(pillRect, boxH / 2f, boxH / 2f, bgPaint)
                if (hasOffer) {
                    canvas.drawText(strikeText, pillRect.centerX(), pillRect.top + strikePaint.textSize + 6f, strikePaint)
                    canvas.drawText(priceText, pillRect.centerX(), pillRect.bottom - 9f, priceTextPaint)
                } else {
                    canvas.drawText(priceText, pillRect.centerX(), pillRect.centerY() + priceTextPaint.textSize * 0.35f, priceTextPaint)
                }
                pillRect.left
            }

            SocialPriceTagStyle.CIRCLE -> {
                val diameter = max(contentW + 22f, priceTextPaint.textSize + extraTopH + 24f)
                    .coerceIn(48f, min(maxBadgeW, cellRect.height() * 0.44f))
                val cx = cellRect.right - edgePad - diameter / 2f
                val cy = cellRect.bottom - edgePad - diameter / 2f
                canvas.drawCircle(cx, cy, diameter / 2f, bgPaint)
                if (hasOffer) {
                    canvas.drawText(strikeText, cx, cy - priceTextPaint.textSize * 0.12f, strikePaint)
                    canvas.drawText(priceText, cx, cy + priceTextPaint.textSize * 0.72f, priceTextPaint)
                } else {
                    canvas.drawText(priceText, cx, cy + priceTextPaint.textSize * 0.35f, priceTextPaint)
                }
                cx - diameter / 2f
            }
        }
    }

    private fun drawCellWatermark(
        canvas: Canvas,
        cellRect: RectF,
        edgePad: Float,
        corner: WatermarkCorner,
        fraction: Float,
        opacity: Float,
        logoBitmap: Bitmap?,
        storeName: String,
        topLeftOccupiedBottom: Float,
        topRightOccupiedBottom: Float
    ) {
        val alphaInt = (opacity.coerceIn(0.30f, 0.80f) * 255f).roundToInt()
        val wmW = (cellRect.width() * fraction).coerceIn(32f, cellRect.width() * 0.28f)
        val wmH = (wmW * 0.65f).coerceAtLeast(24f)

        val rect = when (corner) {
            WatermarkCorner.TOP_RIGHT -> {
                val topY = max(cellRect.top + edgePad, topRightOccupiedBottom + 6f)
                RectF(cellRect.right - edgePad - wmW, topY, cellRect.right - edgePad, topY + wmH)
            }
            WatermarkCorner.TOP_LEFT -> {
                val topY = max(cellRect.top + edgePad, topLeftOccupiedBottom + 6f)
                RectF(cellRect.left + edgePad, topY, cellRect.left + edgePad + wmW, topY + wmH)
            }
            WatermarkCorner.BOTTOM_LEFT -> RectF(
                cellRect.left + edgePad,
                cellRect.bottom - edgePad - wmH,
                cellRect.left + edgePad + wmW,
                cellRect.bottom - edgePad
            )
            WatermarkCorner.BOTTOM_RIGHT -> RectF(
                cellRect.right - edgePad - wmW,
                cellRect.bottom - edgePad - wmH,
                cellRect.right - edgePad,
                cellRect.bottom - edgePad
            )
        }

        if (logoBitmap != null && !logoBitmap.isRecycled) {
            val shadowBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb((alphaInt * 0.28f).roundToInt(), 0, 0, 0)
            }
            canvas.drawRoundRect(rect, 8f, 8f, shadowBg)
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = alphaInt
            }
            drawFitCenterBitmap(canvas, logoBitmap, rect, bmpPaint)
        } else {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(alphaInt, 255, 255, 255)
                textSize = (wmW * 0.26f).coerceIn(11f, 20f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                setShadowLayer(4f, 0f, 1.5f, Color.argb(alphaInt, 0, 0, 0))
            }
            val label = ellipsize(storeName, textPaint, wmW + 24f)
            val pillW = min(textPaint.measureText(label) + 14f, cellRect.width() * 0.42f)
            val pillRect = RectF(
                if (corner == WatermarkCorner.TOP_RIGHT || corner == WatermarkCorner.BOTTOM_RIGHT) {
                    rect.right - pillW
                } else rect.left,
                rect.top,
                if (corner == WatermarkCorner.TOP_RIGHT || corner == WatermarkCorner.BOTTOM_RIGHT) {
                    rect.right
                } else rect.left + pillW,
                rect.top + textPaint.textSize + 10f
            )
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb((alphaInt * 0.48f).roundToInt(), 15, 23, 42)
            }
            canvas.drawRoundRect(pillRect, 8f, 8f, bgPaint)
            canvas.drawText(
                label,
                pillRect.centerX(),
                pillRect.centerY() + textPaint.textSize * 0.34f,
                textPaint
            )
        }
    }

    private fun drawDiagonalWatermarkPattern(
        canvas: Canvas,
        collageRect: RectF,
        storeName: String
    ) {
        canvas.save()
        canvas.clipRect(collageRect)
        val diagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(34, 255, 255, 255)
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(2f, 0f, 1f, Color.argb(26, 0, 0, 0))
        }
        val clean = storeName.ifBlank { "Kazita" }
        val stepX = (diagPaint.measureText(clean) + 95f).coerceAtLeast(180f)
        val stepY = 135f
        canvas.rotate(-28f, collageRect.centerX(), collageRect.centerY())
        val span = max(collageRect.width(), collageRect.height()) * 1.4f
        var y = collageRect.centerY() - span / 2f
        var rowIdx = 0
        while (y < collageRect.centerY() + span / 2f) {
            var x = collageRect.centerX() - span / 2f + (if (rowIdx % 2 == 0) 0f else stepX * 0.5f)
            while (x < collageRect.centerX() + span / 2f) {
                canvas.drawText(clean, x, y, diagPaint)
                x += stepX
            }
            y += stepY
            rowIdx++
        }
        canvas.restore()
    }

    private fun drawBrandFillerCell(
        canvas: Canvas,
        rect: RectF,
        request: SocialPostRenderRequest,
        cleanStoreName: String,
        logoBitmap: Bitmap?,
        qrBitmap: Bitmap?,
        consultanosLabel: String,
        fillerLogoAvgLum: Double = 0.5
    ) {
        val storePrimary = request.store.primaryColorHex.toInt()
        val storeAccent = request.store.accentColorHex.toInt()
        val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                storePrimary,
                blendColors(storePrimary, Color.BLACK, 0.35f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, gradPaint)

        val minSide = min(rect.width(), rect.height())
        val isWide = rect.width() > rect.height() * 1.45f
        val pad = (minSide * 0.08f).coerceIn(10f, 24f)

        val showPhone = request.prefs.includePhone && request.contactWhatsapp.isNotBlank()
        val qrSize = if (qrBitmap != null && !qrBitmap.isRecycled) {
            (minSide * if (isWide) 0.58f else 0.36f).coerceIn(48f, 148f)
        } else 0f

        val logoSize = (minSide * if (isWide) 0.44f else 0.28f).coerceIn(40f, 120f)

        if (isWide) {
            // Horizontal brand block: [Logo] [Store Name + Consultanos + Phone] [QR]
            val contentLeft = rect.left + pad
            val logoRect = RectF(
                contentLeft,
                rect.centerY() - logoSize / 2f,
                contentLeft + logoSize,
                rect.centerY() + logoSize / 2f
            )
            drawFillerLogoOrMonogram(canvas, logoRect, logoBitmap, cleanStoreName, storePrimary)

            val rightQrLeft = if (qrSize > 0f) rect.right - pad - qrSize else rect.right - pad
            if (qrBitmap != null && qrSize > 0f) {
                val qrBg = RectF(
                    rightQrLeft,
                    rect.centerY() - qrSize / 2f,
                    rightQrLeft + qrSize,
                    rect.centerY() + qrSize / 2f
                )
                canvas.drawRoundRect(qrBg, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                val qrDraw = RectF(qrBg.left + 5f, qrBg.top + 5f, qrBg.right - 5f, qrBg.bottom - 5f)
                canvas.drawBitmap(qrBitmap, null, qrDraw, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            val textLeft = logoRect.right + pad * 0.8f
            val textMaxW = (rightQrLeft - textLeft - 10f).coerceAtLeast(60f)
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = (rect.height() * 0.14f).coerceIn(18f, 34f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = blendColors(storeAccent, Color.WHITE, 0.25f)
                textSize = (titlePaint.textSize * 0.72f).coerceIn(14f, 22f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val phonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(230, 255, 255, 255)
                textSize = (subPaint.textSize * 0.86f).coerceIn(12f, 19f)
            }
            val startY = rect.centerY() - (if (showPhone) 16f else 4f)
            canvas.drawText(ellipsize(cleanStoreName, titlePaint, textMaxW), textLeft, startY, titlePaint)
            canvas.drawText(ellipsize(consultanosLabel, subPaint, textMaxW), textLeft, startY + titlePaint.textSize * 0.95f, subPaint)
            if (showPhone) {
                canvas.drawText(
                    ellipsize(request.contactWhatsapp, phonePaint, textMaxW),
                    textLeft,
                    startY + titlePaint.textSize * 0.95f + subPaint.textSize * 1.1f,
                    phonePaint
                )
            }
        } else {
            // Vertical / square brand block
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = (minSide * 0.088f).coerceIn(16f, 32f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = blendColors(storeAccent, Color.WHITE, 0.25f)
                textSize = (titlePaint.textSize * 0.74f).coerceIn(13f, 22f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val phonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(230, 255, 255, 255)
                textSize = (subPaint.textSize * 0.86f).coerceIn(12f, 19f)
                textAlign = Paint.Align.CENTER
            }

            val totalH = logoSize + 12f + titlePaint.textSize + subPaint.textSize +
                (if (showPhone) phonePaint.textSize + 8f else 0f) +
                (if (qrSize > 0f) qrSize + 14f else 0f)
            var cy = (rect.centerY() - totalH / 2f).coerceAtLeast(rect.top + pad)

            val logoRect = RectF(
                rect.centerX() - logoSize / 2f,
                cy,
                rect.centerX() + logoSize / 2f,
                cy + logoSize
            )
            drawFillerLogoOrMonogram(canvas, logoRect, logoBitmap, cleanStoreName, storePrimary)
            cy += logoSize + titlePaint.textSize + 8f

            val maxTextW = rect.width() - pad * 2f
            canvas.drawText(ellipsize(cleanStoreName, titlePaint, maxTextW), rect.centerX(), cy, titlePaint)
            cy += subPaint.textSize + 6f
            canvas.drawText(ellipsize(consultanosLabel, subPaint, maxTextW), rect.centerX(), cy, subPaint)
            if (showPhone) {
                cy += phonePaint.textSize + 6f
                canvas.drawText(ellipsize(request.contactWhatsapp, phonePaint, maxTextW), rect.centerX(), cy, phonePaint)
            }
            if (qrBitmap != null && qrSize > 0f) {
                cy += 12f
                val availQrH = (rect.bottom - pad - cy).coerceAtMost(qrSize)
                if (availQrH >= 42f) {
                    val qrBg = RectF(
                        rect.centerX() - availQrH / 2f,
                        cy,
                        rect.centerX() + availQrH / 2f,
                        cy + availQrH
                    )
                    canvas.drawRoundRect(qrBg, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                    val qrDraw = RectF(qrBg.left + 5f, qrBg.top + 5f, qrBg.right - 5f, qrBg.bottom - 5f)
                    canvas.drawBitmap(qrBitmap, null, qrDraw, Paint(Paint.FILTER_BITMAP_FLAG))
                }
            }
        }
    }

    private fun drawFillerLogoOrMonogram(
        canvas: Canvas,
        logoRect: RectF,
        logoBitmap: Bitmap?,
        cleanStoreName: String,
        storePrimary: Int
    ) {
        if (logoBitmap != null && !logoBitmap.isRecycled) {
            canvas.save()
            val clip = Path().apply { addRoundRect(logoRect, 18f, 18f, Path.Direction.CW) }
            canvas.clipPath(clip)
            drawCenterCropBitmap(canvas, logoBitmap, logoRect)
            canvas.restore()
        } else {
            canvas.drawRoundRect(logoRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            val letter = cleanStoreName.firstOrNull()?.uppercaseChar()?.toString() ?: "K"
            val initPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = storePrimary
                textSize = logoRect.height() * 0.52f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(letter, logoRect.centerX(), logoRect.centerY() + initPaint.textSize * 0.35f, initPaint)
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
        val clean = source.trim()
        if (clean.isEmpty()) return null
        if (!CatalogPhotoPlanner.isPublicHttpsUrl(clean)) {
            CatalogPhotoProcessor.loadOrientedBitmap(
                context = context,
                source = clean,
                maxDimPx = maxDimPx,
                useCache = true
            )?.let { return it }
        }
        return runCatching {
            val loader = Coil.imageLoader(context)
            val req = ImageRequest.Builder(context)
                .data(clean)
                .size(maxDimPx)
                .allowHardware(false)
                .build()
            val result = loader.execute(req)
            if (result is SuccessResult) {
                (result.drawable as? BitmapDrawable)?.bitmap?.let { orig ->
                    orig.copy(Bitmap.Config.ARGB_8888, false) ?: orig
                }
            } else null
        }.getOrNull()
    }

    fun createQrCodeBitmap(
        content: String,
        sizePx: Int = 220,
        darkColor: Int = Color.BLACK,
        lightColor: Int = Color.WHITE
    ): Bitmap? = runCatching {
        val hints = mapOf(
            EncodeHintType.MARGIN to 2,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.Q
        )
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

    private fun drawFitCenterBitmap(
        canvas: Canvas,
        bmp: Bitmap,
        dst: RectF,
        paint: Paint = Paint(Paint.FILTER_BITMAP_FLAG)
    ) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val scale = min(dst.width() / bw, dst.height() / bh)
        val drawW = bw * scale
        val drawH = bh * scale
        val outRect = RectF(
            dst.centerX() - drawW / 2f,
            dst.centerY() - drawH / 2f,
            dst.centerX() + drawW / 2f,
            dst.centerY() + drawH / 2f
        )
        canvas.drawBitmap(bmp, null, outRect, paint)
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
