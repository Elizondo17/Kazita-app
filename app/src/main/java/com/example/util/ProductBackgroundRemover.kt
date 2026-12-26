package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.nio.FloatBuffer
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/**
 * Eliminación opcional y sin conexión del fondo mediante ML Kit Subject Segmentation
 * (Google Play Services en el dispositivo). Si el teléfono no tiene Play Services o el módulo
 * no está disponible, `isAvailable()` devuelve `false` y el botón "Quitar fondo" no se muestra.
 */
object ProductBackgroundRemover {

    @Volatile
    private var availabilityCache: Boolean? = null

    fun isAvailable(context: Context): Boolean {
        availabilityCache?.let { return it }
        val available = runCatching {
            val status = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
            if (status != ConnectionResult.SUCCESS) return@runCatching false
            // Verificar que la clase del SDK esté presente en tiempo de ejecución
            Class.forName("com.google.mlkit.vision.segmentation.subject.SubjectSegmentation")
            true
        }.getOrDefault(false)
        availabilityCache = available
        return available
    }

    /**
     * Recorta el sujeto principal del producto y lo compone sobre `fillColorArgb`.
     * Devuelve `Result.failure` si el módulo no está disponible o falla en el dispositivo.
     */
    suspend fun replaceBackground(
        context: Context,
        source: Bitmap,
        fillColorArgb: Int
    ): Result<Bitmap> = withContext(Dispatchers.Default) {
        if (!isAvailable(context)) {
            return@withContext Result.failure(IllegalStateException("Quitar fondo no está disponible en este teléfono."))
        }
        val maskBuffer = runSubjectSegmentation(source)
            ?: return@withContext Result.failure(IllegalStateException("No se pudo separar el producto del fondo. Probá con mejor luz o fondo más liso."))

        runCatching {
            compositeWithMask(source, maskBuffer, fillColorArgb)
        }
    }

    private suspend fun runSubjectSegmentation(bitmap: Bitmap): FloatBuffer? =
        suspendCancellableCoroutine { cont ->
            runCatching {
                val options = SubjectSegmenterOptions.Builder()
                    .enableForegroundConfidenceMask()
                    .build()
                val segmenter = SubjectSegmentation.getClient(options)
                val input = InputImage.fromBitmap(bitmap, 0)
                segmenter.process(input)
                    .addOnSuccessListener { result ->
                        val mask = result.foregroundConfidenceMask
                        runCatching { segmenter.close() }
                        if (cont.isActive) cont.resume(mask)
                    }
                    .addOnFailureListener {
                        runCatching { segmenter.close() }
                        if (cont.isActive) cont.resume(null)
                    }
                cont.invokeOnCancellation {
                    runCatching { segmenter.close() }
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }

    internal fun compositeWithMask(
        source: Bitmap,
        maskBuffer: FloatBuffer,
        fillColorArgb: Int
    ): Bitmap {
        val w = source.width
        val h = source.height
        val total = w * h
        val srcPixels = IntArray(total)
        source.getPixels(srcPixels, 0, w, 0, 0, w, h)
        maskBuffer.rewind()

        val fillR = Color.red(fillColorArgb)
        val fillG = Color.green(fillColorArgb)
        val fillB = Color.blue(fillColorArgb)
        val outPixels = IntArray(total)

        for (i in 0 until total) {
            val confidence = if (maskBuffer.hasRemaining()) maskBuffer.get() else 0f
            // Borde suave entre 0.30 y 0.65 para evitar recortes duros
            val alpha = ((confidence - 0.30f) / 0.35f).coerceIn(0f, 1f)
            val invA = 1f - alpha
            val px = srcPixels[i]
            val r = (Color.red(px) * alpha + fillR * invA).roundToInt().coerceIn(0, 255)
            val g = (Color.green(px) * alpha + fillG * invA).roundToInt().coerceIn(0, 255)
            val b = (Color.blue(px) * alpha + fillB * invA).roundToInt().coerceIn(0, 255)
            outPixels[i] = Color.rgb(r, g, b)
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(out).drawColor(fillColorArgb)
        out.setPixels(outPixels, 0, w, 0, 0, w, h)
        return out
    }
}
