package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.example.data.model.BRANDING_OPACITY_MAX_PERCENT
import com.example.data.model.BRANDING_SIZE_MIN_PERCENT
import com.example.data.model.BrandingAnchor9
import com.example.data.model.BrandingMode
import com.example.data.model.BrandingPlacementRect
import com.example.data.model.BrandingPreset
import com.example.data.model.LogoBackground
import com.example.data.model.LogoColorVariant
import com.example.data.model.LogoShape
import com.example.data.model.PUBLIC_CATALOG_SAFE_MAX_BYTES
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialWatermarkSize
import com.example.data.model.StoreBrandingConfig
import com.example.data.model.WatermarkScope
import com.example.data.model.chooseAutoVariantWithHysteresis
import com.example.data.model.computeCenterSealAnchor
import com.example.data.model.computePlacementRectFromPercent
import com.example.data.model.needsAutoBackdropForOriginal
import com.example.data.model.resolveNonCollidingWatermarkRect
import com.example.data.model.shouldEmbedPublicLogoInCatalog
import com.example.data.model.snapBrandingPercent
import com.example.data.model.validateLogoQuality
import com.example.util.LogoBrandingProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StoreBrandingTest {

    private fun makeSolidBitmap(w: Int, h: Int, color: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(w * h) { color }
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp
    }

    private fun makeEmblemWithWhiteMarginAndInnerWhite(): Bitmap {
        val w = 200
        val h = 200
        val green = Color.parseColor("#065F46")
        val pixels = IntArray(w * h) { Color.WHITE }
        for (y in 0 until h) {
            val dy = y - 100
            for (x in 0 until w) {
                val dx = x - 100
                val distSq = dx * dx + dy * dy
                if (distSq <= 55 * 55 && distSq > 22 * 22) {
                    pixels[y * w + x] = green
                }
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun makeHangTagWithWhiteBg(): Bitmap {
        val w = 160
        val h = 220
        val amber = Color.parseColor("#B45309")
        val pixels = IntArray(w * h) { Color.WHITE }
        for (y in 30 until 190) {
            for (x in 30 until 130) {
                val dx = x - 80
                val dy = y - 58
                if (dx * dx + dy * dy > 10 * 10) {
                    pixels[y * w + x] = amber
                }
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun makeWhiteLogoOnTransparent(): Bitmap {
        val w = 180
        val h = 120
        val pixels = IntArray(w * h) { Color.TRANSPARENT }
        for (y in 20 until 100) {
            for (x in 20 until 160) {
                pixels[y * w + x] = Color.WHITE
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun makeWideTextLogo(): Bitmap {
        val w = 360
        val h = 80
        val ink = Color.parseColor("#0F172A")
        val pixels = IntArray(w * h) { Color.TRANSPARENT }
        for (y in 24 until 56) {
            for (x in 20 until 340) {
                if ((x / 20) % 2 == 1) pixels[y * w + x] = ink
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, w, 0, 0, w, h)
        }
    }

    private fun makeTinyLogo(): Bitmap = makeSolidBitmap(120, 120, Color.parseColor("#DC2626"))

    @Test
    fun cropLogoMargins_removesOuterWhiteAndKeepsPadding() {
        val emblem = makeEmblemWithWhiteMarginAndInnerWhite()
        val cropped = LogoBrandingProcessor.cropLogoMargins(emblem, paddingFraction = 0.02f, whiteThreshold = 245)
        assertTrue("Cropped width should be significantly smaller than 200 (got ${cropped.width})", cropped.width < 130)
        assertTrue("Cropped height should be significantly smaller than 200 (got ${cropped.height})", cropped.height < 130)
        assertTrue("Cropped should preserve full circle", cropped.width >= 108)
    }

    @Test
    fun removeConnectedWhiteBackground_preservesInternalWhites() {
        val emblem = makeEmblemWithWhiteMarginAndInnerWhite()
        val cleaned = LogoBrandingProcessor.removeConnectedWhiteBackground(emblem, threshold = 245)
        // Corner connected to border must become transparent
        assertEquals(0, Color.alpha(cleaned.getPixel(5, 5)))
        // Inner white circle isolated by green ring must remain opaque white
        val innerPixel = cleaned.getPixel(100, 100)
        assertTrue("Inner white should remain opaque (alpha=${Color.alpha(innerPixel)})", Color.alpha(innerPixel) > 230)
    }

    @Test
    fun autoVariantWithHysteresis_avoidsFlickering() {
        // Without prior choice
        assertTrue(chooseAutoVariantWithHysteresis(0.30, null))
        assertFalse(chooseAutoVariantWithHysteresis(0.75, null))
        // Inside hysteresis band (0.46..0.58), keeps previous decision
        assertTrue(chooseAutoVariantWithHysteresis(0.54, previousIsLightLogo = true))
        assertFalse(chooseAutoVariantWithHysteresis(0.54, previousIsLightLogo = false))
        // Beyond band, flips cleanly
        assertFalse(chooseAutoVariantWithHysteresis(0.65, previousIsLightLogo = true))
        assertTrue(chooseAutoVariantWithHysteresis(0.40, previousIsLightLogo = false))
        // Original logo backdrop detection
        assertTrue(needsAutoBackdropForOriginal(logoAvgLuminance = 0.88, zoneLuminance = 0.82))
        assertFalse(needsAutoBackdropForOriginal(logoAvgLuminance = 0.10, zoneLuminance = 0.90))
    }

    @Test
    fun percentPlacementAndSnapGuides_consistentAcrossFormats() {
        val square = BrandingPlacementRect(0f, 0f, 540f, 540f)
        val story = BrandingPlacementRect(0f, 0f, 540f, 960f)
        val pSq = computePlacementRectFromPercent(square, 92f, 8f, 80f, 60f, edgePad = 12f)
        val pSt = computePlacementRectFromPercent(story, 92f, 8f, 80f, 60f, edgePad = 12f)
        // Relative edge stays top-right on both formats
        assertTrue(pSq.right > square.width * 0.85f && pSq.top < square.height * 0.2f)
        assertTrue(pSt.right > story.width * 0.85f && pSt.top < story.height * 0.2f)

        val snapped = snapBrandingPercent(49.2f, 32.8f)
        assertEquals(50f, snapped.xPercent, 0.01f)
        assertEquals(33.3f, snapped.yPercent, 0.01f)
        assertEquals(50f, snapped.snappedVerticalGuide)
        assertEquals(33.3f, snapped.snappedHorizontalGuide)
    }

    @Test
    fun centerSealAnchor_snapsToGridIntersections() {
        val collage = BrandingPlacementRect(0f, 0f, 600f, 600f)
        // 2x2 exact center intersection (300, 300)
        assertEquals(300f to 300f, computeCenterSealAnchor(collage, 2, 2))
        // 3x3 intersection closest to center (col=1 or 2, row=1 or 2 => 200 or 400)
        val (x33, y33) = computeCenterSealAnchor(collage, 3, 3)
        assertTrue(x33 == 200f || x33 == 400f)
        assertTrue(y33 == 200f || y33 == 400f)
        // 3x4 exact row intersection at 300, col at 200 or 400
        val (x34, y34) = computeCenterSealAnchor(collage, 3, 4)
        assertTrue(x34 == 200f || x34 == 400f)
        assertEquals(300f, y34, 0.1f)
        // 3x2 row at 300
        val (_, y32) = computeCenterSealAnchor(collage, 3, 2)
        assertEquals(300f, y32, 0.1f)
        // 2x3 col at 300
        val (x23, _) = computeCenterSealAnchor(collage, 2, 3)
        assertEquals(300f, x23, 0.1f)
    }

    @Test
    fun collisionDisplacement_movesMarkWithoutHiding() {
        val cell = BrandingPlacementRect(0f, 0f, 400f, 400f)
        val offerBadge = BrandingPlacementRect(280f, 12f, 388f, 60f)
        val desired = BrandingPlacementRect(300f, 12f, 388f, 70f)
        val res = resolveNonCollidingWatermarkRect(desired, cell, listOf(offerBadge), edgePad = 12f)
        assertTrue(res.wasDisplaced)
        assertFalse(res.rect.intersects(offerBadge))
        assertTrue(res.displacementReason.isNotBlank())
    }

    @Test
    fun presetsAndCustomTransitionAndQualityWarnings() {
        val base = StoreBrandingConfig(storeId = "s1")
        val roundSeal = StoreBrandingConfig.applyPreset(base, BrandingPreset.ROUND_SEAL)
        assertEquals(LogoShape.CIRCLE, roundSeal.shape)
        assertEquals(LogoBackground.WHITE, roundSeal.background)
        assertEquals(BrandingPreset.ROUND_SEAL, roundSeal.preset)

        val hangTag = StoreBrandingConfig.applyPreset(base, BrandingPreset.HANG_TAG)
        assertEquals(LogoShape.HANG_TAG, hangTag.shape)

        val bordered = StoreBrandingConfig.applyPreset(base, BrandingPreset.BORDERED_BADGE)
        assertEquals(LogoBackground.GLASS, bordered.background)

        val strong = StoreBrandingConfig.applyPreset(base, BrandingPreset.STRONG)
        assertEquals(WatermarkScope.BOTH, strong.scope)

        val discreet = StoreBrandingConfig.applyPreset(base, BrandingPreset.DISCREET)
        assertEquals(BrandingAnchor9.TOP_RIGHT.xPercent, discreet.posXPercent, 0.01f)
        assertEquals(BrandingPreset.CUSTOM, discreet.markCustom().preset)

        // Small logo warning (< 512 px)
        val smallQ = validateLogoQuality(240, 600)
        assertTrue(smallQ.isTooSmall)
        assertNotNull(smallQ.warningMessage)
        assertFalse(validateLogoQuality(512, 512).isTooSmall)

        // Min legible warning (< 48 px at 1080 width in 2-column grid => 540 * 0.05 = 27 px)
        val tinyMark = base.copy(sizePercent = BRANDING_SIZE_MIN_PERCENT, modeRaw = BrandingMode.LOGO.name)
        assertTrue(tinyMark.isBelowMinLegibleSize(cols = 2))
        val goodMark = base.copy(sizePercent = 20f, modeRaw = BrandingMode.LOGO.name)
        assertFalse(goodMark.isBelowMinLegibleSize(cols = 2))
    }

    @Test
    fun migrationFromLegacySocialPrefs_preservesSizeOpacityAndFillEmpty() {
        val legacy = SocialPostPreferences(
            watermarkEnabled = true,
            watermarkSizeName = SocialWatermarkSize.MEDIUM.name,
            watermarkOpacity = 0.75f,
            fillEmptyWithBrand = false,
            diagonalWatermark = true
        )
        val migrated = StoreBrandingConfig.migrateFromLegacySocialPrefs("store_1", legacy, hasCustomStoreLogo = true)
        assertEquals(BrandingMode.LOGO, migrated.mode)
        assertEquals(20f, migrated.sizePercent, 0.01f)
        assertEquals(75f, migrated.opacityPercent, 0.01f)
        assertFalse(migrated.fillEmptyWithBrand)

        // Firestore map round-trip
        val map = migrated.copy(customPhrase = "Hecho en casa", opacityPercent = BRANDING_OPACITY_MAX_PERCENT).toFirestoreMap("store_1")
        val restored = StoreBrandingConfig.fromFirestoreMap("store_1", map)
        assertNotNull(restored)
        assertEquals("Hecho en casa", restored!!.customPhrase)
        assertEquals(100f, restored.opacityPercent, 0.01f)
    }

    @Test
    fun shouldEmbedPublicLogo_respects900KbCatalogBudget() {
        val sampleUri = "data:image/png;base64,iVBORw0KGgo="
        assertEquals(sampleUri, shouldEmbedPublicLogoInCatalog(200_000, sampleUri))
        assertEquals("", shouldEmbedPublicLogoInCatalog(PUBLIC_CATALOG_SAFE_MAX_BYTES - 5, sampleUri))
        assertEquals(sampleUri, shouldEmbedPublicLogoInCatalog(100_000, "", existingPublicLogo = sampleUri))
    }

    @Test
    fun renderAllFiveTestLogos_acrossAllShapesAndBackgrounds_succeeds() {
        val logos = listOf(
            makeEmblemWithWhiteMarginAndInnerWhite(),
            makeHangTagWithWhiteBg(),
            makeWhiteLogoOnTransparent(),
            makeWideTextLogo(),
            makeTinyLogo()
        )
        val bgs = listOf(Color.WHITE, Color.parseColor("#0F172A"), Color.parseColor("#065F46"))
        val formats = listOf(360 to 640, 400 to 400, 400 to 500)

        for (logo in logos) {
            val report = validateLogoQuality(logo.width, logo.height)
            for (shape in LogoShape.entries) {
                val cfg = StoreBrandingConfig(
                    storeId = "s1",
                    modeRaw = BrandingMode.LOGO_AND_NAME.name,
                    shapeRaw = shape.name,
                    backgroundRaw = LogoBackground.GLASS.name,
                    colorVariantRaw = LogoColorVariant.AUTO.name,
                    autoCropMargins = true,
                    removeWhiteBg = true
                )
                val processed = LogoBrandingProcessor.processLogoBitmap(logo, report, cfg)
                val (fw, fh) = formats[shape.ordinal % formats.size]
                val target = Bitmap.createBitmap(fw, fh, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(target)
                canvas.drawColor(bgs[shape.ordinal % bgs.size])
                val rect = RectF(40f, 40f, 200f, 180f)
                LogoBrandingProcessor.drawBrandedMark(
                    canvas = canvas,
                    rect = rect,
                    config = cfg,
                    logoBitmap = processed.bitmap,
                    storeName = "Kazita",
                    storePrimaryColor = Color.parseColor("#065F46"),
                    storeAccentColor = Color.parseColor("#D97706"),
                    zoneLuminance = LogoBrandingProcessor.calculateBitmapLuminance(target, rect),
                    logoAvgLuminance = processed.avgLuminance
                )
                assertTrue(target.width == fw && target.height == fh)
            }
        }
    }
}
