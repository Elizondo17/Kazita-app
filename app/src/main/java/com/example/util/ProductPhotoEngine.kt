package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.data.model.AutoEnhanceSuggestion
import com.example.data.model.BatchPhotoEditResult
import com.example.data.model.CropAspectRatio
import com.example.data.model.MAX_PHOTO_ORIGINAL_DIM_PX
import com.example.data.model.MAX_PHOTO_PREVIEW_DIM_PX
import com.example.data.model.MAX_PHOTO_WORKING_DIM_PX
import com.example.data.model.PHOTO_OUTPUT_COMPRESS_QUALITY
import com.example.data.model.PhotoEditorMath
import com.example.data.model.PhotoSaveOutcome
import com.example.data.model.ProductBgFillMode
import com.example.data.model.ProductPhotoEditParams
import com.example.data.model.StoredProductPhotoMeta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Motor no destructivo del Editor de Fotos de Kazita.
 * - Guarda la foto original comprimida (máx. 1600 px) en `filesDir/product_photos/originals/`
 *   cuando hay espacio disponible, y los parámetros de edición en SharedPreferences.
 * - Siempre edita a partir de la original para no acumular pérdida de calidad.
 * - Corrige orientación EXIF antes de editar, limita resolución de trabajo a 2048 px,
 *   procesa fuera del hilo principal y recicla bitmaps intermedios.
 */
object ProductPhotoEngine {
    private const val PREFS_NAME = "kazita_product_photo_editor"
    private const val KEY_HIDE_TIPS = "hide_photo_tips"
    private const val MIN_FREE_BYTES_FOR_ORIGINAL = 12L * 1024L * 1024L
    private const val ORIGINALS_DIR = "product_photos/originals"
    private const val EDITED_DIR = "product_photos/edited"
    private const val CAMERA_CACHE_DIR = "camera_captures"

    fun shouldShowPhotoTips(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_HIDE_TIPS, false)
    }

    fun setHidePhotoTips(context: Context, hide: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HIDE_TIPS, hide)
            .apply()
    }

    fun createCameraCaptureUri(context: Context): Uri {
        val dir = File(context.cacheDir, CAMERA_CACHE_DIR).apply { mkdirs() }
        // Limpiar capturas viejas (> 24 h)
        val cutoff = System.currentTimeMillis() - 86_400_000L
        dir.listFiles()?.forEach { f ->
            if (f.lastModified() < cutoff) runCatching { f.delete() }
        }
        val file = File(dir, "cap_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun slotPrefsKey(storeId: String, photoKey: String): String =
        "meta_${storeId.trim()}_${photoKey.trim()}"

    fun readMeta(context: Context, storeId: String, photoKey: String): StoredProductPhotoMeta? {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(slotPrefsKey(storeId, photoKey), null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            StoredProductPhotoMeta(
                originalPath = o.optString("orig", ""),
                currentPath = o.optString("curr", ""),
                photoVersion = o.optString("ver", ""),
                editParams = ProductPhotoEditParams.fromJsonString(o.optString("params", "")),
                originalMissingDueToSpace = o.optBoolean("noOrigSpace", false)
            )
        }.getOrNull()
    }

    fun writeMeta(context: Context, storeId: String, photoKey: String, meta: StoredProductPhotoMeta) {
        val json = JSONObject().apply {
            put("orig", meta.originalPath)
            put("curr", meta.currentPath)
            put("ver", meta.photoVersion)
            put("params", meta.editParams.toJsonString())
            put("noOrigSpace", meta.originalMissingDueToSpace)
        }.toString()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(slotPrefsKey(storeId, photoKey), json)
            .apply()
    }

    fun hasOriginalSaved(context: Context, storeId: String, photoKey: String): Boolean {
        val meta = readMeta(context, storeId, photoKey) ?: return false
        return meta.originalPath.isNotBlank() && File(meta.originalPath).exists()
    }

    fun findMetaByCurrentUri(context: Context, storeId: String, uri: String): Pair<String, StoredProductPhotoMeta>? {
        val clean = uri.trim()
        if (clean.isEmpty()) return null
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prefix = "meta_${storeId.trim()}_"
        prefs.all.forEach { (k, v) ->
            if (!k.startsWith(prefix)) return@forEach
            val raw = v as? String ?: return@forEach
            val o = runCatching { JSONObject(raw) }.getOrNull() ?: return@forEach
            val curr = o.optString("curr", "")
            val orig = o.optString("orig", "")
            if (curr == clean || (orig.isNotBlank() && Uri.fromFile(File(orig)).toString() == clean) ||
                (curr.isNotBlank() && Uri.fromFile(File(curr)).toString() == clean)
            ) {
                val photoKey = k.removePrefix(prefix)
                return photoKey to StoredProductPhotoMeta(
                    originalPath = orig,
                    currentPath = curr,
                    photoVersion = o.optString("ver", ""),
                    editParams = ProductPhotoEditParams.fromJsonString(o.optString("params", "")),
                    originalMissingDueToSpace = o.optBoolean("noOrigSpace", false)
                )
            }
        }
        return null
    }

    /**
     * Lee bytes desde content://, file://, path absoluto, data URI o http(s)://.
     */
    fun readSourceBytes(context: Context, source: String): ByteArray? {
        val clean = source.trim()
        if (clean.isEmpty()) return null
        return runCatching {
            when {
                clean.startsWith("data:image/", ignoreCase = true) -> {
                    val idx = clean.indexOf(',')
                    if (idx > 0 && idx < clean.lastIndex) {
                        Base64.decode(clean.substring(idx + 1), Base64.DEFAULT)
                    } else null
                }
                clean.startsWith("content://", ignoreCase = true) ||
                    clean.startsWith("file://", ignoreCase = true) -> {
                    context.contentResolver.openInputStream(Uri.parse(clean))?.use { it.readBytes() }
                }
                clean.startsWith("http://", ignoreCase = true) ||
                    clean.startsWith("https://", ignoreCase = true) -> {
                    val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 6000
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode in 200..299) conn.inputStream.use { it.readBytes() } else null
                    } finally {
                        conn.disconnect()
                    }
                }
                clean.startsWith("/") -> {
                    val f = File(clean)
                    if (f.exists()) f.readBytes() else null
                }
                else -> null
            }
        }.getOrNull()
    }

    /**
     * Decodifica un Bitmap desde bytes corrigiendo orientación EXIF y escalando a `maxDimPx`.
     */
    fun decodeOrientedBitmapFromBytes(bytes: ByteArray, maxDimPx: Int = MAX_PHOTO_WORKING_DIM_PX): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val rawMax = max(bounds.outWidth, bounds.outHeight)
        if (rawMax <= 0) return null
        var inSample = 1
        while (rawMax / inSample > maxDimPx * 2) {
            inSample *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = inSample }
        ) ?: return null

        val orientation = runCatching {
            ExifInterface(ByteArrayInputStream(bytes))
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val tf = PhotoEditorMath.exifOrientationToTransform(orientation)
        val matrix = Matrix()
        if (tf.rotationDegrees != 0f) matrix.postRotate(tf.rotationDegrees)
        if (tf.flipHorizontal || tf.flipVertical) {
            matrix.preScale(if (tf.flipHorizontal) -1f else 1f, if (tf.flipVertical) -1f else 1f)
        }
        val oriented = if (!matrix.isIdentity) {
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated !== decoded && !decoded.isRecycled) decoded.recycle()
            rotated
        } else {
            decoded
        }
        val scaled = scaleDown(oriented, maxDimPx)
        if (scaled !== oriented && !oriented.isRecycled) oriented.recycle()
        return scaled
    }

    suspend fun loadOrientedForEditor(
        context: Context,
        storeId: String,
        photoKey: String,
        sourceUri: String,
        maxDimPx: Int = MAX_PHOTO_PREVIEW_DIM_PX
    ): Triple<Bitmap?, StoredProductPhotoMeta?, Boolean> = withContext(Dispatchers.IO) {
        val existingMeta = readMeta(context, storeId, photoKey)
            ?: findMetaByCurrentUri(context, storeId, sourceUri)?.second
        val preferredSource = if (existingMeta != null && existingMeta.originalPath.isNotBlank() && File(existingMeta.originalPath).exists()) {
            existingMeta.originalPath
        } else {
            sourceUri
        }
        val bytes = readSourceBytes(context, preferredSource)
            ?: readSourceBytes(context, sourceUri)
            ?: return@withContext Triple(null, existingMeta, false)
        val bmp = decodeOrientedBitmapFromBytes(bytes, maxDimPx)
        val fromOriginal = preferredSource == existingMeta?.originalPath && existingMeta.originalPath.isNotBlank()
        Triple(bmp, existingMeta, fromOriginal)
    }

    fun computeAutoEnhance(bitmap: Bitmap): AutoEnhanceSuggestion {
        val sample = scaleDown(bitmap, 160)
        return try {
            val w = sample.width
            val h = sample.height
            val pixels = IntArray(w * h)
            sample.getPixels(pixels, 0, w, 0, 0, w, h)
            val hist = IntArray(256)
            for (px in pixels) {
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                val lum = (0.2126f * r + 0.7152f * g + 0.0722f * b).roundToInt().coerceIn(0, 255)
                hist[lum]++
            }
            PhotoEditorMath.computeAutoEnhanceFromHistogram(hist, pixels.size)
        } finally {
            if (sample !== bitmap && !sample.isRecycled) sample.recycle()
        }
    }

    /**
     * Aplica todos los parámetros de edición (giro 90°, espejo, enderezado sin bordes vacíos,
     * recorte, color y nitidez) sobre un Bitmap fuente ya corregido por EXIF.
     * Nunca muta `source`.
     */
    fun applyEditsToBitmap(
        source: Bitmap,
        params: ProductPhotoEditParams,
        maxOutputDimPx: Int = MAX_PHOTO_WORKING_DIM_PX
    ): Bitmap {
        var current: Bitmap = source.copy(Bitmap.Config.ARGB_8888, false)
        try {
            // 1. Giro de 90° + espejo
            val quarter = PhotoEditorMath.normalizeQuarterTurns(params.rotationQuarterTurns)
            if (quarter != 0 || params.flipHorizontal || params.flipVertical) {
                val m = Matrix()
                if (quarter != 0) m.postRotate(quarter * 90f)
                if (params.flipHorizontal || params.flipVertical) {
                    m.postScale(if (params.flipHorizontal) -1f else 1f, if (params.flipVertical) -1f else 1f)
                }
                val transformed = Bitmap.createBitmap(current, 0, 0, current.width, current.height, m, true)
                if (transformed !== current) {
                    current.recycle()
                    current = transformed
                }
            }

            // 2. Enderezado (-15°..+15°) con recorte automático inscrito sin bordes vacíos
            val straight = params.straightenDegrees.coerceIn(-15f, 15f)
            val rotW = current.width
            val rotH = current.height
            if (kotlin.math.abs(straight) > 0.05f) {
                val rotated = Bitmap.createBitmap(rotW, rotH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(rotated)
                val m = Matrix()
                val zoom = PhotoEditorMath.computeStraightenZoomFactor(rotW.toFloat(), rotH.toFloat(), straight)
                val cx = rotW / 2f
                val cy = rotH / 2f
                m.postTranslate(-cx, -cy)
                m.postRotate(straight)
                m.postScale(zoom, zoom)
                m.postTranslate(cx, cy)
                canvas.drawBitmap(current, m, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                current.recycle()
                current = rotated
            }

            // 3. Recorte normalizado (si se usó zoom automático arriba, el espacio ya está lleno sin bordes vacíos)
            val cropRect = params.cropRect
            if (!cropRect.isFull()) {
                val x = (cropRect.left * current.width).roundToInt().coerceIn(0, current.width - 1)
                val y = (cropRect.top * current.height).roundToInt().coerceIn(0, current.height - 1)
                val w = (cropRect.width * current.width).roundToInt().coerceIn(1, current.width - x)
                val h = (cropRect.height * current.height).roundToInt().coerceIn(1, current.height - y)
                val cropped = Bitmap.createBitmap(current, x, y, w, h)
                if (cropped !== current) {
                    current.recycle()
                    current = cropped
                }
            }

            // 4. Límite de resolución de trabajo (máx 2048 px)
            val scaled = scaleDown(current, maxOutputDimPx)
            if (scaled !== current) {
                current.recycle()
                current = scaled
            }

            // 5. ColorMatrix (brillo, contraste, saturación, calidez)
            if (kotlin.math.abs(params.brightness) > 0.25f ||
                kotlin.math.abs(params.contrast) > 0.25f ||
                kotlin.math.abs(params.saturation) > 0.25f ||
                kotlin.math.abs(params.warmth) > 0.25f
            ) {
                val colored = Bitmap.createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(colored)
                val cm = ColorMatrix(
                    PhotoEditorMath.buildColorMatrixValues(
                        brightness = params.brightness,
                        contrast = params.contrast,
                        saturation = params.saturation,
                        warmth = params.warmth
                    )
                )
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = ColorMatrixColorFilter(cm)
                }
                canvas.drawBitmap(current, 0f, 0f, paint)
                current.recycle()
                current = colored
            }

            // 6. Nitidez (unsharp mask liviana)
            if (params.sharpness > 0.5f) {
                val sharpened = applySharpness(current, params.sharpness.coerceIn(0f, 100f) / 100f)
                if (sharpened !== current) {
                    current.recycle()
                    current = sharpened
                }
            }

            return current
        } catch (t: Throwable) {
            if (!current.isRecycled) current.recycle()
            throw t
        }
    }

    private fun applySharpness(src: Bitmap, amount01: Float): Bitmap {
        val w = src.width
        val h = src.height
        if (w < 3 || h < 3 || amount01 <= 0.01f) return src
        val pixels = IntArray(w * h)
        val out = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val k = amount01 * 0.85f // Suave para evitar halos
        System.arraycopy(pixels, 0, out, 0, pixels.size)
        for (y in 1 until h - 1) {
            val row = y * w
            for (x in 1 until w - 1) {
                val idx = row + x
                val c = pixels[idx]
                val l = pixels[idx - 1]
                val r = pixels[idx + 1]
                val u = pixels[idx - w]
                val d = pixels[idx + w]

                val cr = (c shr 16) and 0xFF
                val cg = (c shr 8) and 0xFF
                val cb = c and 0xFF

                val avgR = (((l shr 16) and 0xFF) + ((r shr 16) and 0xFF) + ((u shr 16) and 0xFF) + ((d shr 16) and 0xFF)) * 0.25f
                val avgG = (((l shr 8) and 0xFF) + ((r shr 8) and 0xFF) + ((u shr 8) and 0xFF) + ((d shr 8) and 0xFF)) * 0.25f
                val avgB = ((l and 0xFF) + (r and 0xFF) + (u and 0xFF) + (d and 0xFF)) * 0.25f

                val nr = (cr + (cr - avgR) * k).roundToInt().coerceIn(0, 255)
                val ng = (cg + (cg - avgG) * k).roundToInt().coerceIn(0, 255)
                val nb = (cb + (cb - avgB) * k).roundToInt().coerceIn(0, 255)
                out[idx] = (c and -0x1000000) or (nr shl 16) or (ng shl 8) or nb
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(out, 0, w, 0, 0, w, h)
        }
    }

    /**
     * Guarda una edición de forma NO destructiva:
     * - Si todavía no existe original y hay espacio libre (>12 MB), guarda original comprimida (máx. 1600 px).
     * - Siempre renderiza el resultado final a partir de la original (si existe) con calidad 85 (WEBP/JPEG).
     * - Genera un nombre de archivo versionado (`photoVersion` SHA-256 corto) para que catálogo,
     *   publicaciones en collage y PDF tomen inmediatamente la foto nueva sin caché viejo.
     */
    suspend fun saveEditedPhoto(
        context: Context,
        storeId: String,
        photoKey: String,
        sourceUri: String,
        params: ProductPhotoEditParams,
        storeBrandColorArgb: Int = Color.WHITE
    ): Result<PhotoSaveOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val existingMeta = readMeta(context, storeId, photoKey)
                ?: findMetaByCurrentUri(context, storeId, sourceUri)?.second
            val origDir = File(context.filesDir, ORIGINALS_DIR).apply { mkdirs() }
            val editDir = File(context.filesDir, EDITED_DIR).apply { mkdirs() }

            var originalPath = existingMeta?.originalPath.orEmpty()
            var savedOriginal = originalPath.isNotBlank() && File(originalPath).exists()
            var lowSpaceWarning = false

            val sourceBytes = if (savedOriginal) {
                File(originalPath).readBytes()
            } else {
                readSourceBytes(context, sourceUri)
                    ?: error("No se pudo leer la foto original.")
            }

            val workingFull = decodeOrientedBitmapFromBytes(sourceBytes, MAX_PHOTO_WORKING_DIM_PX)
                ?: error("Formato de imagen no compatible.")

            try {
                // Guardar original comprimida (máx 1600 px) si todavía no existe
                if (!savedOriginal) {
                    val hasSpace = runCatching { context.filesDir.usableSpace >= MIN_FREE_BYTES_FOR_ORIGINAL }.getOrDefault(true)
                    if (hasSpace) {
                        val origBmp = scaleDown(workingFull, MAX_PHOTO_ORIGINAL_DIM_PX)
                        try {
                            val (origBytes, origExt) = compressPreferred(origBmp, PHOTO_OUTPUT_COMPRESS_QUALITY)
                            if (origBytes.isNotEmpty()) {
                                val origFile = File(origDir, "orig_${photoKey.replace(Regex("[^a-zA-Z0-9_]"), "_")}.$origExt")
                                FileOutputStream(origFile).use { it.write(origBytes) }
                                originalPath = origFile.absolutePath
                                savedOriginal = true
                            }
                        } finally {
                            if (origBmp !== workingFull && !origBmp.isRecycled) origBmp.recycle()
                        }
                    } else {
                        lowSpaceWarning = true
                    }
                }

                // Opcional: quitar fondo con ML Kit antes de recortar/colorizar
                val bgApplied = if (params.bgFillMode != ProductBgFillMode.NONE && ProductBackgroundRemover.isAvailable(context)) {
                    val fillColor = resolveFillColor(params.bgFillMode, params.bgColorHex, storeBrandColorArgb)
                    ProductBackgroundRemover.replaceBackground(context, workingFull, fillColor)
                        .getOrNull() ?: workingFull
                } else {
                    workingFull
                }

                val edited = try {
                    applyEditsToBitmap(bgApplied, params, MAX_PHOTO_WORKING_DIM_PX)
                } finally {
                    if (bgApplied !== workingFull && !bgApplied.isRecycled) bgApplied.recycle()
                }

                try {
                    val (outBytes, outExt) = compressPreferred(edited, PHOTO_OUTPUT_COMPRESS_QUALITY)
                    check(outBytes.isNotEmpty()) { "No se pudo comprimir la foto editada." }
                    val version = PhotoEditorMath.computePhotoVersion(outBytes)
                    val safeKey = photoKey.replace(Regex("[^a-zA-Z0-9_]"), "_")
                    val outFile = File(editDir, "ed_${safeKey}_$version.$outExt")
                    FileOutputStream(outFile).use { it.write(outBytes) }

                    // Borrar edición anterior distinta si estaba en product_photos/edited
                    existingMeta?.currentPath?.takeIf { it.isNotBlank() && it != outFile.absolutePath && it.contains(EDITED_DIR) }?.let { oldPath ->
                        runCatching { File(oldPath).delete() }
                    }

                    val savedUri = Uri.fromFile(outFile).toString()
                    val origUri = if (savedOriginal) Uri.fromFile(File(originalPath)).toString() else ""
                    writeMeta(
                        context,
                        storeId,
                        photoKey,
                        StoredProductPhotoMeta(
                            originalPath = originalPath,
                            currentPath = outFile.absolutePath,
                            photoVersion = version,
                            editParams = params,
                            originalMissingDueToSpace = lowSpaceWarning
                        )
                    )

                    PhotoSaveOutcome(
                        savedUri = savedUri,
                        originalUri = origUri,
                        photoVersion = version,
                        savedOriginal = savedOriginal,
                        lowSpaceWarning = lowSpaceWarning,
                        editParams = params
                    )
                } finally {
                    if (!edited.isRecycled) edited.recycle()
                }
            } finally {
                if (!workingFull.isRecycled) workingFull.recycle()
            }
        }
    }

    /**
     * Restaura la foto original guardada localmente para ese producto/slot y cambia la versión.
     */
    suspend fun restoreOriginal(
        context: Context,
        storeId: String,
        photoKey: String
    ): Result<PhotoSaveOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val meta = readMeta(context, storeId, photoKey)
                ?: error("No hay una foto original guardada.")
            val origFile = File(meta.originalPath)
            check(meta.originalPath.isNotBlank() && origFile.exists()) { "La foto original ya no está en el dispositivo." }
            val bytes = origFile.readBytes()
            val version = PhotoEditorMath.computePhotoVersion(bytes)
            val origUri = Uri.fromFile(origFile).toString()
            writeMeta(
                context,
                storeId,
                photoKey,
                StoredProductPhotoMeta(
                    originalPath = meta.originalPath,
                    currentPath = meta.originalPath,
                    photoVersion = version,
                    editParams = ProductPhotoEditParams(),
                    originalMissingDueToSpace = false
                )
            )
            PhotoSaveOutcome(
                savedUri = origUri,
                originalUri = origUri,
                photoVersion = version,
                savedOriginal = true,
                lowSpaceWarning = false,
                editParams = ProductPhotoEditParams()
            )
        }
    }

    /**
     * Edición en lote: aplica recorte centrado (1:1 o 4:5) y opcionalmente "Mejorar" automático
     * sobre la foto principal de cada producto seleccionado.
     */
    suspend fun applyBatchEdit(
        context: Context,
        storeId: String,
        targets: List<Pair<String, String>>, // (productId, photoUrl)
        aspectRatio: CropAspectRatio,
        autoEnhance: Boolean,
        onProgress: (done: Int, total: Int) -> Unit
    ): BatchPhotoEditResult = withContext(Dispatchers.IO) {
        var okCount = 0
        var failCount = 0
        var lowSpaceCount = 0
        val updated = linkedMapOf<String, Pair<String, String>>()

        targets.forEachIndexed { idx, (productId, photoUrl) ->
            val outcome = runCatching {
                val (loaded, _, _) = loadOrientedForEditor(context, storeId, productId, photoUrl, MAX_PHOTO_WORKING_DIM_PX)
                val bmp = loaded ?: error("Sin imagen")
                val params = try {
                    val crop = PhotoEditorMath.computeCenteredCropRect(bmp.width.toFloat(), bmp.height.toFloat(), aspectRatio)
                    val enhance = if (autoEnhance) computeAutoEnhance(bmp) else null
                    ProductPhotoEditParams(
                        aspectRatioRaw = aspectRatio.name,
                        cropLeft = crop.left,
                        cropTop = crop.top,
                        cropRight = crop.right,
                        cropBottom = crop.bottom,
                        brightness = enhance?.brightness ?: 0f,
                        contrast = enhance?.contrast ?: 0f,
                        saturation = enhance?.saturation ?: 0f,
                        autoEnhanced = autoEnhance
                    )
                } finally {
                    if (!bmp.isRecycled) bmp.recycle()
                }
                saveEditedPhoto(context, storeId, productId, photoUrl, params).getOrThrow()
            }
            outcome.onSuccess {
                okCount++
                if (it.lowSpaceWarning) lowSpaceCount++
                updated[productId] = it.savedUri to it.photoVersion
            }.onFailure {
                failCount++
            }
            withContext(Dispatchers.Main) {
                onProgress(idx + 1, targets.size)
            }
        }

        BatchPhotoEditResult(
            totalAttempted = targets.size,
            succeededCount = okCount,
            failedCount = failCount,
            lowSpaceCount = lowSpaceCount,
            updatedPhotosByProductId = updated
        )
    }

    fun resolveFillColor(mode: ProductBgFillMode, customHex: String, storeBrandColorArgb: Int): Int = when (mode) {
        ProductBgFillMode.WHITE -> Color.WHITE
        ProductBgFillMode.GRAY -> Color.rgb(240, 242, 245)
        ProductBgFillMode.STORE_COLOR -> {
            if (customHex.isNotBlank()) runCatching { Color.parseColor(customHex) }.getOrDefault(storeBrandColorArgb)
            else storeBrandColorArgb
        }
        ProductBgFillMode.NONE -> Color.WHITE
    }

    private fun scaleDown(source: Bitmap, maxDim: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDim) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val dstW = (source.width * scale).roundToInt().coerceAtLeast(1)
        val dstH = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, dstW, dstH, true)
    }

    private fun compressPreferred(bitmap: Bitmap, quality: Int): Pair<ByteArray, String> {
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
        val webpOut = ByteArrayOutputStream()
        val webpOk = runCatching { bitmap.compress(format, quality.coerceIn(10, 95), webpOut) }.getOrDefault(false)
        if (webpOk && webpOut.size() > 0) {
            return webpOut.toByteArray() to "webp"
        }
        val jpgOut = ByteArrayOutputStream()
        runCatching { bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(10, 95), jpgOut) }
        return jpgOut.toByteArray() to "jpg"
    }
}
