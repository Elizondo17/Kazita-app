package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.LruCache
import com.example.data.model.KazitaProduct
import com.example.data.model.PublicCatalogSnapshot
import com.example.data.model.PublicPhotoRef
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Entrada individual dentro de `public_photos/{storeId}/packs/{packId}`.
 */
data class PublicPhotoPackEntry(
    val data: String = "",
    val v: String = "",
    val w: Int = 0,
    val h: Int = 0
)

/**
 * Paquete público de miniaturas en Firestore (`public_photos/{storeId}/packs/{packId}`).
 */
data class PublicPhotoPack(
    val storeId: String = "",
    val packId: String = "",
    val photos: Map<String, PublicPhotoPackEntry> = emptyMap(),
    val totalBytes: Int = 0,
    val updatedAtMs: Long = 0L
)

/**
 * Resultado de codificar una miniatura + marcador borroso LQIP para un producto.
 */
data class EncodedCatalogPhoto(
    val dataUri: String,
    val lqipDataUri: String,
    val v: String,
    val w: Int,
    val h: Int,
    val rawBytes: Int,
    val mimeType: String
)

/**
 * Reporte de uso de fotos públicas de una tienda respecto a los límites de Spark.
 */
data class CatalogPhotoQuotaReport(
    val totalLocalPhotos: Int = 0,
    val totalExternalHttpsPhotos: Int = 0,
    val totalPackBytes: Int = 0,
    val packCount: Int = 0,
    val exceedsBytesLimit: Boolean = false,
    val exceedsCountLimit: Boolean = false
) {
    val needsWarning: Boolean get() = exceedsBytesLimit || exceedsCountLimit
}

/**
 * Plan incremental de actualización de paquetes de fotos en `public_photos`.
 */
data class CatalogPhotoPackPlan(
    val packsToWrite: List<PublicPhotoPack>,
    val packIdsToDelete: List<String>,
    val photoRefsByProductId: Map<String, PublicPhotoRef>,
    val lqipByProductId: Map<String, String>,
    val quota: CatalogPhotoQuotaReport,
    val regeneratedCount: Int,
    val reusedCount: Int,
    val removedCount: Int,
    val finalPacks: List<PublicPhotoPack>
)

/**
 * Estado observable para la migración/preparación por lotes en Ajustes.
 */
data class CatalogPhotoMigrationState(
    val isRunning: Boolean = false,
    val processedCount: Int = 0,
    val totalCount: Int = 0,
    val resumeCursor: Int = 0,
    val failedCount: Int = 0,
    val quotaReport: CatalogPhotoQuotaReport? = null,
    val message: String? = null
) {
    val canResume: Boolean get() = !isRunning && resumeCursor in 1 until totalCount
}

/**
 * Planificador puro (sin dependencias Android) para empaquetar miniaturas públicas
 * en `public_photos/{storeId}/packs/{packId}` respetando límites del plan Spark.
 */
object CatalogPhotoPlanner {
    const val PUBLIC_PHOTOS_COLLECTION = "public_photos"
    const val PUBLIC_PHOTOS_PACKS_SUBCOLLECTION = "packs"
    const val MAX_PHOTOS_PER_PACK = 12
    const val MAX_PACK_BYTES = 700_000
    const val MAX_PHOTO_DATA_URI_CHARS = 72_000
    const val MAX_LQIP_CHARS = 1_200
    const val TARGET_PHOTO_MAX_DIM_PX = 480
    const val TARGET_PHOTO_MAX_BYTES = 40 * 1024
    const val REDUCED_PHOTO_MAX_DIM_PX = 360
    const val REDUCED_PHOTO_MAX_BYTES = 26 * 1024
    const val LQIP_MAX_DIM_PX = 16
    const val STORE_PHOTO_QUOTA_WARN_BYTES = 6 * 1024 * 1024
    const val STORE_PHOTO_QUOTA_WARN_COUNT = 150
    const val MIGRATION_BATCH_SIZE = 12

    fun isPublicHttpsUrl(raw: String): Boolean {
        val clean = raw.trim()
        if (clean.isEmpty() || clean.length > 600) return false
        if (clean.any { it.isWhitespace() || it.code < 0x20 }) return false
        if (!clean.startsWith("https://", ignoreCase = true)) return false
        return runCatching {
            val uri = URI(clean)
            uri.scheme.equals("https", ignoreCase = true) &&
                !uri.host.isNullOrBlank() &&
                uri.host.contains('.')
        }.getOrDefault(false)
    }

    fun isLocalOrNonPublicPhoto(raw: String): Boolean {
        val clean = raw.trim()
        return clean.isNotEmpty() && !isPublicHttpsUrl(clean)
    }

    fun computeShortHash(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val sb = StringBuilder(10)
        for (i in 0 until 5) {
            val b = digest[i].toInt() and 0xFF
            sb.append(b.toString(16).padStart(2, '0'))
        }
        return sb.toString()
    }

    fun computeSourceVersion(photoUrl: String): String {
        return computeShortHash(photoUrl.trim().toByteArray(Charsets.UTF_8))
    }

    fun estimateEntryBytes(key: String, entry: PublicPhotoPackEntry): Int {
        return key.toByteArray(Charsets.UTF_8).size +
            entry.data.toByteArray(Charsets.UTF_8).size +
            entry.v.toByteArray(Charsets.UTF_8).size +
            64
    }

    fun estimatePackBytes(photos: Map<String, PublicPhotoPackEntry>): Int {
        if (photos.isEmpty()) return 0
        return photos.entries.sumOf { (k, v) -> estimateEntryBytes(k, v) } + 160
    }

    /**
     * Cuenta cuántas fotos visibles aún no están publicadas en el snapshot actual
     * (nuevas, modificadas, o locales sin `photoRef`).
     */
    fun countUnpublishedCatalogPhotos(
        products: List<KazitaProduct>,
        snapshot: PublicCatalogSnapshot?
    ): Int {
        val visibleWithPhoto = products.filter { it.active && it.visible && it.photoUrl.trim().isNotEmpty() }
        if (visibleWithPhoto.isEmpty()) return 0
        if (snapshot == null) return visibleWithPhoto.size
        val byId = snapshot.items.associateBy { it.id }
        return visibleWithPhoto.count { prod ->
            val cleanUrl = prod.photoUrl.trim()
            val item = byId[prod.id] ?: return@count true
            if (isPublicHttpsUrl(cleanUrl)) {
                item.photoUrl.trim() != cleanUrl
            } else {
                val ref = item.photoRef
                ref == null || !ref.isValid
            }
        }
    }

    fun buildQuotaReport(
        localPhotosCount: Int,
        externalHttpsCount: Int,
        packs: List<PublicPhotoPack>
    ): CatalogPhotoQuotaReport {
        val totalBytes = packs.sumOf { if (it.totalBytes > 0) it.totalBytes else estimatePackBytes(it.photos) }
        return CatalogPhotoQuotaReport(
            totalLocalPhotos = localPhotosCount,
            totalExternalHttpsPhotos = externalHttpsCount,
            totalPackBytes = totalBytes,
            packCount = packs.size,
            exceedsBytesLimit = totalBytes > STORE_PHOTO_QUOTA_WARN_BYTES,
            exceedsCountLimit = localPhotosCount > STORE_PHOTO_QUOTA_WARN_COUNT
        )
    }

    /**
     * Reparte y actualiza paquetes incrementalmente:
     * - URLs `https://` públicas nunca entran a `public_photos`.
     * - Solo se reescriben los paquetes tocados.
     * - Se eliminan fotos de productos borrados, ocultos o que pasaron a `https://`.
     * - Paquetes vacíos se marcan para borrado.
     */
    fun planPacks(
        storeId: String,
        existingPacks: List<PublicPhotoPack>,
        currentProducts: List<KazitaProduct>,
        newlyEncoded: Map<String, EncodedCatalogPhoto>,
        existingLqipByProductId: Map<String, String> = emptyMap(),
        nowMs: Long = System.currentTimeMillis()
    ): CatalogPhotoPackPlan {
        val visibleActive = currentProducts.filter { it.active && it.visible }
        val localProducts = visibleActive.filter { isLocalOrNonPublicPhoto(it.photoUrl) }
        val externalHttpsCount = visibleActive.count { isPublicHttpsUrl(it.photoUrl) }
        val validLocalIds = localProducts.map { it.id }.toSet()

        // Mapa mutable de paquetes existentes preservando el orden por packId
        val packMaps = linkedMapOf<String, MutableMap<String, PublicPhotoPackEntry>>()
        val originalPackSnapshots = hashMapOf<String, Map<String, PublicPhotoPackEntry>>()
        existingPacks.sortedBy { it.packId }.forEach { pack ->
            val copy = linkedMapOf<String, PublicPhotoPackEntry>()
            copy.putAll(pack.photos)
            packMaps[pack.packId] = copy
            originalPackSnapshots[pack.packId] = pack.photos.toMap()
        }

        // Índice actual productId -> packId
        val currentLocation = hashMapOf<String, String>()
        var removedCount = 0
        val toRemoveEntries = mutableListOf<Pair<String, String>>()
        packMaps.forEach { (packId, entries) ->
            entries.keys.forEach { key ->
                if (key !in validLocalIds) {
                    toRemoveEntries.add(packId to key)
                } else {
                    currentLocation[key] = packId
                }
            }
        }
        toRemoveEntries.forEach { (packId, key) ->
            packMaps[packId]?.remove(key)
            removedCount++
        }

        var regeneratedCount = 0
        var reusedCount = 0
        val dirtyPackIds = linkedSetOf<String>()
        toRemoveEntries.forEach { (packId, _) -> dirtyPackIds.add(packId) }

        val refs = linkedMapOf<String, PublicPhotoRef>()
        val lqips = linkedMapOf<String, String>()

        fun allocatePackId(): String {
            var idx = 1
            while (true) {
                val candidate = "pack_${idx.toString().padStart(3, '0')}"
                if (candidate !in packMaps) {
                    packMaps[candidate] = linkedMapOf()
                    return candidate
                }
                idx++
            }
        }

        fun packFitsEntry(packId: String, key: String, entry: PublicPhotoPackEntry): Boolean {
            val map = packMaps[packId] ?: return false
            val simulated = map.toMutableMap()
            simulated[key] = entry
            return simulated.size <= MAX_PHOTOS_PER_PACK && estimatePackBytes(simulated) < MAX_PACK_BYTES
        }

        for (prod in localProducts.sortedBy { it.id }) {
            val encoded = newlyEncoded[prod.id]
            val existingPackId = currentLocation[prod.id]
            val existingEntry = existingPackId?.let { packMaps[it]?.get(prod.id) }

            if (encoded != null) {
                val entry = PublicPhotoPackEntry(
                    data = encoded.dataUri,
                    v = encoded.v,
                    w = encoded.w,
                    h = encoded.h
                )
                val sameAsExisting = existingEntry != null && existingEntry.v == entry.v
                if (sameAsExisting && existingPackId != null) {
                    reusedCount++
                    refs[prod.id] = PublicPhotoRef(pack = existingPackId, key = prod.id, v = existingEntry.v)
                    val lqip = encoded.lqipDataUri.ifBlank { existingLqipByProductId[prod.id].orEmpty() }
                    if (lqip.isNotBlank()) lqips[prod.id] = lqip.take(MAX_LQIP_CHARS)
                    continue
                }

                regeneratedCount++
                val targetPackId = when {
                    existingPackId != null && packFitsEntry(existingPackId, prod.id, entry) -> existingPackId
                    else -> {
                        if (existingPackId != null) {
                            packMaps[existingPackId]?.remove(prod.id)
                            dirtyPackIds.add(existingPackId)
                        }
                        packMaps.keys.firstOrNull { packFitsEntry(it, prod.id, entry) } ?: allocatePackId()
                    }
                }
                packMaps.getOrPut(targetPackId) { linkedMapOf() }[prod.id] = entry
                currentLocation[prod.id] = targetPackId
                dirtyPackIds.add(targetPackId)
                refs[prod.id] = PublicPhotoRef(pack = targetPackId, key = prod.id, v = entry.v)
                if (encoded.lqipDataUri.isNotBlank()) {
                    lqips[prod.id] = encoded.lqipDataUri.take(MAX_LQIP_CHARS)
                }
            } else if (existingPackId != null && existingEntry != null) {
                reusedCount++
                refs[prod.id] = PublicPhotoRef(pack = existingPackId, key = prod.id, v = existingEntry.v)
                val lqip = existingLqipByProductId[prod.id].orEmpty()
                if (lqip.isNotBlank()) lqips[prod.id] = lqip.take(MAX_LQIP_CHARS)
            }
        }

        val packsToWrite = mutableListOf<PublicPhotoPack>()
        val packIdsToDelete = mutableListOf<String>()
        val finalPacks = mutableListOf<PublicPhotoPack>()

        packMaps.entries.sortedBy { it.key }.forEach { (packId, entries) ->
            if (entries.isEmpty()) {
                if (packId in originalPackSnapshots) {
                    packIdsToDelete.add(packId)
                }
            } else {
                val bytes = estimatePackBytes(entries)
                val built = PublicPhotoPack(
                    storeId = storeId,
                    packId = packId,
                    photos = entries.toMap(),
                    totalBytes = bytes,
                    updatedAtMs = nowMs
                )
                finalPacks.add(built)
                if (packId in dirtyPackIds && originalPackSnapshots[packId] != entries) {
                    packsToWrite.add(built)
                }
            }
        }

        val quota = buildQuotaReport(
            localPhotosCount = localProducts.size,
            externalHttpsCount = externalHttpsCount,
            packs = finalPacks
        )

        return CatalogPhotoPackPlan(
            packsToWrite = packsToWrite,
            packIdsToDelete = packIdsToDelete,
            photoRefsByProductId = refs,
            lqipByProductId = lqips,
            quota = quota,
            regeneratedCount = regeneratedCount,
            reusedCount = reusedCount,
            removedCount = removedCount,
            finalPacks = finalPacks
        )
    }
}

/**
 * Procesador compartido de imágenes para catálogo web, catálogo en PDF y publicaciones en collage.
 * Corrige orientación EXIF, elimina metadatos al re-codificar y genera miniaturas WEBP/JPEG <= 40 KB + LQIP 16 px.
 */
object CatalogPhotoProcessor {
    private const val PREFS_NAME = "kazita_catalog_photo_meta"
    private const val MAX_MEMORY_CACHE_ENTRIES = 40
    private val bitmapCache = object : LruCache<String, Bitmap>(MAX_MEMORY_CACHE_ENTRIES) {}

    data class CachedPhotoMeta(
        val sourceHash: String,
        val v: String,
        val lqip: String,
        val reducedQuality: Boolean
    )

    fun readCachedMeta(context: Context, storeId: String, productId: String): CachedPhotoMeta? {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString("${storeId}__${productId}", null) ?: return null
            val parts = raw.split('|')
            if (parts.size < 4) return null
            CachedPhotoMeta(
                sourceHash = parts[0],
                v = parts[1],
                reducedQuality = parts[2] == "1",
                lqip = parts.drop(3).joinToString("|")
            )
        }.getOrNull()
    }

    fun writeCachedMeta(context: Context, storeId: String, productId: String, meta: CachedPhotoMeta) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val encoded = "${meta.sourceHash}|${meta.v}|${if (meta.reducedQuality) "1" else "0"}|${meta.lqip}"
            prefs.edit().putString("${storeId}__${productId}", encoded).apply()
        }
    }

    fun removeCachedMeta(context: Context, storeId: String, productId: String) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().remove("${storeId}__${productId}").apply()
        }
    }

    /**
     * Carga un Bitmap desde URI local, archivo, data URI base64 o URL HTTP(S),
     * con orientación EXIF corregida y redimensionado proporcionalmente a `maxDimPx`.
     */
    fun loadOrientedBitmap(
        context: Context,
        source: String,
        maxDimPx: Int = CatalogPhotoPlanner.TARGET_PHOTO_MAX_DIM_PX,
        useCache: Boolean = false
    ): Bitmap? {
        val clean = source.trim()
        if (clean.isEmpty()) return null
        val cacheKey = "$maxDimPx|$clean"
        if (useCache) {
            bitmapCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return it }
        }
        val bytes = readSourceBytes(context, clean) ?: return null
        val bmp = decodeOrientedFromBytes(bytes, maxDimPx) ?: return null
        if (useCache) {
            bitmapCache.put(cacheKey, bmp)
        }
        return bmp
    }

    fun decodeDataUriBitmap(dataUri: String): Bitmap? {
        val clean = dataUri.trim()
        if (!clean.startsWith("data:image/", ignoreCase = true)) return null
        val commaIdx = clean.indexOf(',')
        if (commaIdx <= 0 || commaIdx >= clean.lastIndex) return null
        val base64Part = clean.substring(commaIdx + 1)
        val raw = runCatching { Base64.decode(base64Part, Base64.DEFAULT) }.getOrNull() ?: return null
        return BitmapFactory.decodeByteArray(raw, 0, raw.size)
    }

    /**
     * Codifica miniatura pública (WEBP con fallback a JPEG, sin EXIF, objetivo <= 40 KB)
     * más marcador borroso LQIP de 16 px.
     */
    fun encodeThumbnailAndLqip(
        context: Context,
        source: String,
        reducedQuality: Boolean = false
    ): EncodedCatalogPhoto? {
        val clean = source.trim()
        if (clean.isEmpty()) return null
        val maxDim = if (reducedQuality) {
            CatalogPhotoPlanner.REDUCED_PHOTO_MAX_DIM_PX
        } else {
            CatalogPhotoPlanner.TARGET_PHOTO_MAX_DIM_PX
        }
        val targetBytes = if (reducedQuality) {
            CatalogPhotoPlanner.REDUCED_PHOTO_MAX_BYTES
        } else {
            CatalogPhotoPlanner.TARGET_PHOTO_MAX_BYTES
        }
        val bitmap = loadOrientedBitmap(context, clean, maxDimPx = maxDim) ?: return null
        return try {
            encodeFromBitmap(bitmap, maxDim = maxDim, targetMaxBytes = targetBytes, reducedQuality = reducedQuality)
        } finally {
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    /**
     * Versión directa sobre `Bitmap` (reutilizable en tests unitarios sin IO).
     */
    fun encodeFromBitmap(
        source: Bitmap,
        maxDim: Int = CatalogPhotoPlanner.TARGET_PHOTO_MAX_DIM_PX,
        targetMaxBytes: Int = CatalogPhotoPlanner.TARGET_PHOTO_MAX_BYTES,
        reducedQuality: Boolean = false
    ): EncodedCatalogPhoto {
        val dimCandidates = if (reducedQuality) {
            listOf(maxDim.coerceAtMost(360), 300, 240)
        } else {
            listOf(maxDim.coerceAtMost(480), 400, 320, 260)
        }.distinct()
        val qualityCandidates = if (reducedQuality) {
            listOf(68, 58, 48, 38)
        } else {
            listOf(78, 72, 65, 55, 45)
        }

        val format = preferredWebpFormat()
        var chosenBytes = ByteArray(0)
        var chosenMime = if (format == Bitmap.CompressFormat.JPEG) "image/jpeg" else "image/webp"
        var chosenW = source.width
        var chosenH = source.height

        outer@ for (dim in dimCandidates) {
            val scaled = scaleDownKeepingAspect(source, dim)
            try {
                for (q in qualityCandidates) {
                    val compressed = compressBitmap(scaled, format, q)
                    val candidateBytes: ByteArray
                    val candidateMime: String
                    if (compressed.isNotEmpty()) {
                        candidateBytes = compressed
                        candidateMime = "image/webp"
                    } else {
                        candidateBytes = compressBitmap(scaled, Bitmap.CompressFormat.JPEG, q)
                        candidateMime = "image/jpeg"
                    }
                    chosenBytes = candidateBytes
                    chosenMime = candidateMime
                    chosenW = scaled.width
                    chosenH = scaled.height
                    if (candidateBytes.size <= targetMaxBytes && candidateBytes.isNotEmpty()) {
                        break@outer
                    }
                }
            } finally {
                if (scaled !== source && !scaled.isRecycled) {
                    scaled.recycle()
                }
            }
        }

        val base64 = Base64.encodeToString(chosenBytes, Base64.NO_WRAP)
        val dataUri = "data:$chosenMime;base64,$base64"
        val versionHash = CatalogPhotoPlanner.computeShortHash(chosenBytes)

        val lqipBmp = scaleDownKeepingAspect(source, CatalogPhotoPlanner.LQIP_MAX_DIM_PX)
        val lqipBytes = try {
            val webpLqip = compressBitmap(lqipBmp, format, 45)
            if (webpLqip.isNotEmpty() && webpLqip.size <= 700) {
                webpLqip to "image/webp"
            } else {
                compressBitmap(lqipBmp, Bitmap.CompressFormat.JPEG, 40) to "image/jpeg"
            }
        } finally {
            if (lqipBmp !== source && !lqipBmp.isRecycled) {
                lqipBmp.recycle()
            }
        }
        val lqipUri = if (lqipBytes.first.isNotEmpty()) {
            "data:${lqipBytes.second};base64," + Base64.encodeToString(lqipBytes.first, Base64.NO_WRAP)
        } else {
            ""
        }

        return EncodedCatalogPhoto(
            dataUri = dataUri,
            lqipDataUri = lqipUri.take(CatalogPhotoPlanner.MAX_LQIP_CHARS),
            v = versionHash,
            w = chosenW,
            h = chosenH,
            rawBytes = chosenBytes.size,
            mimeType = chosenMime
        )
    }

    internal fun scaleDownKeepingAspect(source: Bitmap, maxDim: Int): Bitmap {
        val w = source.width.coerceAtLeast(1)
        val h = source.height.coerceAtLeast(1)
        val largest = max(w, h)
        if (largest <= maxDim) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val dstW = (w * scale).roundToInt().coerceAtLeast(1)
        val dstH = (h * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, dstW, dstH, true)
    }

    private fun preferredWebpFormat(): Bitmap.CompressFormat {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
    }

    private fun compressBitmap(bitmap: Bitmap, format: Bitmap.CompressFormat, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val ok = runCatching { bitmap.compress(format, quality.coerceIn(10, 95), out) }.getOrDefault(false)
        return if (ok) out.toByteArray() else ByteArray(0)
    }

    private fun readSourceBytes(context: Context, source: String): ByteArray? {
        return runCatching {
            when {
                source.startsWith("data:image/", ignoreCase = true) -> {
                    val idx = source.indexOf(',')
                    if (idx > 0 && idx < source.lastIndex) {
                        Base64.decode(source.substring(idx + 1), Base64.DEFAULT)
                    } else null
                }
                source.startsWith("content://", ignoreCase = true) ||
                    source.startsWith("file://", ignoreCase = true) -> {
                    context.contentResolver.openInputStream(Uri.parse(source))?.use { it.readBytes() }
                }
                source.startsWith("http://", ignoreCase = true) ||
                    source.startsWith("https://", ignoreCase = true) -> {
                    val conn = (URL(source).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 3000
                        readTimeout = 3000
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode in 200..299) conn.inputStream.use { it.readBytes() } else null
                    } finally {
                        conn.disconnect()
                    }
                }
                source.startsWith("/") -> {
                    val f = File(source)
                    if (f.exists()) f.readBytes() else null
                }
                else -> null
            }
        }.getOrNull()
    }

    private fun decodeOrientedFromBytes(bytes: ByteArray, maxDimPx: Int): Bitmap? {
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

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
        }

        val oriented = if (!matrix.isIdentity) {
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated !== decoded && !decoded.isRecycled) decoded.recycle()
            rotated
        } else {
            decoded
        }

        val scaled = scaleDownKeepingAspect(oriented, maxDimPx)
        if (scaled !== oriented && !oriented.isRecycled) {
            oriented.recycle()
        }
        return scaled
    }
}
