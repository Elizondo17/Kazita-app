package com.example

import com.example.data.model.CropAspectRatio
import com.example.data.model.KazitaProduct
import com.example.data.model.NormalizedCropRect
import com.example.data.model.PhotoEditorMath
import com.example.data.model.ProductBgFillMode
import com.example.data.model.ProductPhotoEditParams
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicCatalogSnapshotItem
import com.example.data.model.countUnpublishedCatalogChanges
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PhotoEditorTest {

    @Test
    fun straightenZoomAndInscribedCrop_hasNoEmptyCornersAndStaysInBounds() {
        val w = 1200f
        val h = 900f
        val angles = listOf(0f, -15f, -7.5f, 3.2f, 10f, 15f)
        for (angle in angles) {
            val zoom = PhotoEditorMath.computeStraightenZoomFactor(w, h, angle)
            val frac = PhotoEditorMath.computeInscribedRectFraction(w, h, angle)
            assertTrue("zoom >= 1 for $angle", zoom >= 1f)
            assertTrue("frac in (0.1..1] for $angle", frac in 0.1f..1f)
            if (angle == 0f) {
                assertEquals(1f, zoom, 0.0001f)
                assertEquals(1f, frac, 0.0001f)
            } else {
                assertTrue("zoom strictly > 1 for $angle", zoom > 1f)
                assertTrue("frac strictly < 1 for $angle", frac < 1f)
            }
            val px = PhotoEditorMath.computeSafeCropPixels(
                rotatedWidth = w.toInt(),
                rotatedHeight = h.toInt(),
                straightenDegrees = angle,
                cropRect = NormalizedCropRect(0f, 0f, 1f, 1f)
            )
            assertTrue("x >= 0", px[0] >= 0)
            assertTrue("y >= 0", px[1] >= 0)
            assertTrue("x + w <= width", px[0] + px[2] <= w.toInt())
            assertTrue("y + h <= height", px[1] + px[3] <= h.toInt())
            assertTrue("w > 0 && h > 0", px[2] > 0 && px[3] > 0)
        }
    }

    @Test
    fun exifOrientationToTransform_coversAllEightOrientations() {
        assertEquals(0f, PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_NORMAL).rotationDegrees, 0.01f)
        assertTrue(PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_FLIP_HORIZONTAL).flipHorizontal)
        assertEquals(180f, PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_ROTATE_180).rotationDegrees, 0.01f)
        assertTrue(PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_FLIP_VERTICAL).flipVertical)
        val transpose = PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_TRANSPOSE)
        assertEquals(90f, transpose.rotationDegrees, 0.01f)
        assertTrue(transpose.flipHorizontal)
        assertEquals(90f, PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_ROTATE_90).rotationDegrees, 0.01f)
        val transverse = PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_TRANSVERSE)
        assertEquals(270f, transverse.rotationDegrees, 0.01f)
        assertTrue(transverse.flipHorizontal)
        assertEquals(270f, PhotoEditorMath.exifOrientationToTransform(PhotoEditorMath.EXIF_ROTATE_270).rotationDegrees, 0.01f)
    }

    @Test
    fun colorMatrix_identityBrightnessContrastSaturationWarmth() {
        val id = PhotoEditorMath.buildColorMatrixValues()
        assertEquals(1f, id[0], 0.001f)
        assertEquals(1f, id[6], 0.001f)
        assertEquals(1f, id[12], 0.001f)
        assertEquals(0f, id[4], 0.001f)

        val bright = PhotoEditorMath.buildColorMatrixValues(brightness = 40f)
        assertTrue("positive brightness increases offset", bright[4] > 30f)

        val highContrast = PhotoEditorMath.buildColorMatrixValues(contrast = 50f)
        assertTrue("positive contrast increases gain", highContrast[0] > 1.2f)

        val grayscale = PhotoEditorMath.buildColorMatrixValues(saturation = -100f)
        assertEquals(grayscale[0], grayscale[5], 0.001f)
        assertEquals(grayscale[1], grayscale[6], 0.001f)
        assertEquals(grayscale[2], grayscale[7], 0.001f)

        val warm = PhotoEditorMath.buildColorMatrixValues(warmth = 60f)
        assertTrue("warmth boosts red relative to blue", warm[0] > warm[12])
    }

    @Test
    fun editParamsJsonRoundTrip_isNonCumulativeAndPreservesAllFields() {
        val original = ProductPhotoEditParams(
            rotationQuarterTurns = -1,
            straightenDegrees = 6.5f,
            flipHorizontal = true,
            flipVertical = false,
            aspectRatioRaw = CropAspectRatio.PORTRAIT_4_5.name,
            cropLeft = 0.1f,
            cropTop = 0.05f,
            cropRight = 0.9f,
            cropBottom = 0.95f,
            brightness = 12f,
            contrast = 18f,
            saturation = 8f,
            warmth = -10f,
            sharpness = 25f,
            autoEnhanced = true,
            bgFillModeRaw = ProductBgFillMode.WHITE.name,
            bgColorHex = "#FFFFFF"
        )
        val restored = ProductPhotoEditParams.fromJsonString(original.toJsonString())
        assertEquals(3, restored.rotationQuarterTurns)
        assertEquals(6.5f, restored.straightenDegrees, 0.01f)
        assertTrue(restored.flipHorizontal)
        assertFalse(restored.flipVertical)
        assertEquals(CropAspectRatio.PORTRAIT_4_5, restored.aspectRatio)
        assertEquals(12f, restored.brightness, 0.01f)
        assertEquals(18f, restored.contrast, 0.01f)
        assertEquals(8f, restored.saturation, 0.01f)
        assertEquals(-10f, restored.warmth, 0.01f)
        assertEquals(25f, restored.sharpness, 0.01f)
        assertTrue(restored.autoEnhanced)
        assertEquals(ProductBgFillMode.WHITE, restored.bgFillMode)

        // Reset color must preserve geometry without degrading params
        val colorReset = restored.resetColor()
        assertFalse(colorReset.hasColorAdjustments())
        assertTrue(colorReset.hasGeometryAdjustments())
        assertEquals(3, colorReset.rotationQuarterTurns)
    }

    @Test
    fun centeredCropRect_matchesBatchTargets1x1And4x5() {
        val squareFromWide = PhotoEditorMath.computeCenteredCropRect(1600f, 1000f, CropAspectRatio.SQUARE_1_1)
        val cropW = squareFromWide.width * 1600f
        val cropH = squareFromWide.height * 1000f
        assertTrue("1:1 crop ratio close to 1.0", abs(cropW / cropH - 1f) < 0.02f)

        val p45FromSquare = PhotoEditorMath.computeCenteredCropRect(1000f, 1000f, CropAspectRatio.PORTRAIT_4_5)
        val p45W = p45FromSquare.width * 1000f
        val p45H = p45FromSquare.height * 1000f
        assertTrue("4:5 crop ratio close to 0.8", abs(p45W / p45H - 0.8f) < 0.02f)
    }

    @Test
    fun autoEnhanceFromHistogram_isGentleOnDarkLowContrastPhoto() {
        val hist = IntArray(256)
        for (i in 40..110) hist[i] = 100
        val suggestion = PhotoEditorMath.computeAutoEnhanceFromHistogram(hist, 71 * 100)
        assertTrue("brightness lifts dark photo gently", suggestion.brightness in 1f..20f)
        assertTrue("contrast expands narrow histogram gently", suggestion.contrast in 1f..28f)
        assertTrue("saturation stays subtle", suggestion.saturation in 0f..12f)
    }

    @Test
    fun galleryReorderAndCoverSelection_enforceMaxThreeAndSyncCover() {
        val base = PhotoEditorMath.resolveGalleryList("a.jpg", listOf("b.jpg", "c.jpg", "d.jpg", "a.jpg"))
        assertEquals(listOf("a.jpg", "b.jpg", "c.jpg"), base)

        val swapped = PhotoEditorMath.reorderGallery(base, 0, 2)
        assertEquals(listOf("b.jpg", "c.jpg", "a.jpg"), swapped)

        val newCover = PhotoEditorMath.setCoverPhoto(swapped, 2)
        assertEquals("a.jpg", newCover.first())
    }

    @Test
    fun photoVersionChange_marksProductAsUnpublishedCatalogChange() {
        val paramsA = ProductPhotoEditParams(brightness = 0f)
        val paramsB = ProductPhotoEditParams(brightness = 15f)
        val verA = PhotoEditorMath.computePhotoVersionFromParams("prod_1", paramsA, 1000L)
        val verB = PhotoEditorMath.computePhotoVersionFromParams("prod_1", paramsB, 1000L)
        assertEquals(10, verA.length)
        assertNotEquals(verA, verB)

        val prod = KazitaProduct(
            id = "prod_1",
            storeId = "st_1",
            name = "Remera",
            category = "Ropa",
            salePrice = 10000.0,
            stock = 5,
            visible = true,
            active = true,
            photoUrl = "file:///photos/ed_prod_1_$verB.webp",
            photoVersion = verB
        )
        val snapshot = PublicCatalogSnapshot(
            storeId = "st_1",
            storeCode = "TEST",
            name = "Tienda Test",
            items = listOf(
                PublicCatalogSnapshotItem(
                    id = "prod_1",
                    name = "Remera",
                    category = "Ropa",
                    salePrice = 10000.0,
                    stock = 5,
                    availabilityStatus = "DISPONIBLE",
                    visible = true,
                    photoUrl = "file:///photos/ed_prod_1_$verA.webp",
                    photoVersion = verA
                )
            )
        )
        assertEquals(1, countUnpublishedCatalogChanges(listOf(prod), snapshot))
    }
}
