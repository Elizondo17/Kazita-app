package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BatchPhotoEditResult
import com.example.data.model.CropAspectRatio
import com.example.data.model.KazitaProduct
import com.example.data.model.PhotoEditorMath
import com.example.data.model.ProductPhotoEditParams
import com.example.ui.theme.LocalKazitaBrand
import com.example.util.ProductPhotoEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Guía rápida con 4 consejos cortos + marco cuadrado de referencia antes de sacar o elegir foto.
 */
@Composable
fun ProductPhotoTipsDialog(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    var dontShowAgain by remember { mutableStateOf(false) }

    fun finish(action: () -> Unit) {
        if (dontShowAgain) ProductPhotoEngine.setHidePhotoTips(context, true)
        action()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.photo_tips_title),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Guía visual cuadrada
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(brand.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(80.dp)) {
                        drawRect(
                            color = brand.primaryContent,
                            topLeft = Offset.Zero,
                            size = Size(size.width, size.height),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        )
                        drawCircle(
                            color = brand.accent.copy(alpha = 0.25f),
                            radius = size.minDimension * 0.28f
                        )
                    }
                    Text(
                        text = stringResource(R.string.photo_tips_square_guide),
                        color = brand.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                    )
                }

                TipRow(Icons.Default.Wallpaper, stringResource(R.string.photo_tips_bg_title), stringResource(R.string.photo_tips_bg_body))
                TipRow(Icons.Default.WbSunny, stringResource(R.string.photo_tips_light_title), stringResource(R.string.photo_tips_light_body))
                TipRow(Icons.Default.CenterFocusStrong, stringResource(R.string.photo_tips_center_title), stringResource(R.string.photo_tips_center_body))
                TipRow(Icons.Default.AutoAwesome, stringResource(R.string.photo_tips_shadow_title), stringResource(R.string.photo_tips_shadow_body))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it }
                    )
                    Text(
                        text = stringResource(R.string.photo_tips_dont_show),
                        fontSize = 12.sp,
                        color = brand.textSecondary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { finish(onTakePhoto) },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("photo_tips_camera_button")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = brand.onAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.photo_tips_take_photo), color = brand.onAccent, maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = { finish(onPickGallery) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("photo_tips_gallery_button")
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.photo_tips_pick_gallery), color = brand.primaryContent, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
private fun TipRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    val brand = LocalKazitaBrand.current
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null, tint = brand.primaryContent, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = brand.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(body, color = brand.textSecondary, fontSize = 12.sp)
        }
    }
}

/**
 * Edición en lote de fotos desde Stock:
 * recorte centrado (1:1 o 4:5) + "Mejorar" automático opcional, vista previa de hasta 3 ejemplos,
 * barra de progreso y posibilidad de revertir cada producto a su original.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchPhotoEditorDialog(
    storeId: String,
    products: List<KazitaProduct>,
    onDismiss: () -> Unit,
    onCompleted: (BatchPhotoEditResult) -> Unit,
    onRevertProductPhoto: (productId: String, restoredUrl: String, restoredVersion: String) -> Unit
) {
    val context = LocalContext.current
    val brand = LocalKazitaBrand.current
    val scope = rememberCoroutineScope()

    val targets = remember(products) { products.filter { it.photoUrl.isNotBlank() } }
    var selectedAspect by remember { mutableStateOf(CropAspectRatio.SQUARE_1_1) }
    var autoEnhance by remember { mutableStateOf(true) }
    var isRunning by remember { mutableStateOf(false) }
    var doneCount by remember { mutableIntStateOf(0) }
    var samplePreviews by remember { mutableStateOf<List<Pair<String, Bitmap>>>(emptyList()) }
    var resultSummary by remember { mutableStateOf<BatchPhotoEditResult?>(null) }

    LaunchedEffect(targets, selectedAspect, autoEnhance) {
        if (isRunning || targets.isEmpty()) return@LaunchedEffect
        val built = withContext(Dispatchers.Default) {
            targets.take(3).mapNotNull { prod ->
                val (loaded, _, _) = ProductPhotoEngine.loadOrientedForEditor(
                    context = context,
                    storeId = storeId,
                    photoKey = prod.id,
                    sourceUri = prod.photoUrl,
                    maxDimPx = 320
                )
                val bmp = loaded ?: return@mapNotNull null
                try {
                    val crop = PhotoEditorMath.computeCenteredCropRect(bmp.width.toFloat(), bmp.height.toFloat(), selectedAspect)
                    val enh = if (autoEnhance) ProductPhotoEngine.computeAutoEnhance(bmp) else null
                    val params = ProductPhotoEditParams(
                        aspectRatioRaw = selectedAspect.name,
                        cropLeft = crop.left,
                        cropTop = crop.top,
                        cropRight = crop.right,
                        cropBottom = crop.bottom,
                        brightness = enh?.brightness ?: 0f,
                        contrast = enh?.contrast ?: 0f,
                        saturation = enh?.saturation ?: 0f,
                        autoEnhanced = autoEnhance
                    )
                    prod.name to ProductPhotoEngine.applyEditsToBitmap(bmp, params, maxOutputDimPx = 320)
                } finally {
                    if (!bmp.isRecycled) bmp.recycle()
                }
            }
        }
        val prev = samplePreviews
        samplePreviews = built
        prev.forEach { if (!it.second.isRecycled) it.second.recycle() }
    }

    DisposableEffect(Unit) {
        onDispose {
            samplePreviews.forEach { if (!it.second.isRecycled) it.second.recycle() }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isRunning) onDismiss() },
        title = {
            Text(
                text = stringResource(R.string.batch_photo_title, targets.size),
                fontWeight = FontWeight.Bold,
                color = brand.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (targets.isEmpty()) {
                    Text(stringResource(R.string.batch_photo_empty), color = brand.textSecondary, fontSize = 13.sp)
                } else {
                    Text(stringResource(R.string.batch_photo_crop_label), color = brand.textPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(CropAspectRatio.SQUARE_1_1, CropAspectRatio.PORTRAIT_4_5).forEach { aspect ->
                            FilterChip(
                                selected = selectedAspect == aspect,
                                onClick = { if (!isRunning) selectedAspect = aspect },
                                label = { Text(aspect.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = brand.primary,
                                    selectedLabelColor = brand.onPrimary
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.batch_photo_enhance_title), color = brand.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(stringResource(R.string.batch_photo_enhance_desc), color = brand.textMuted, fontSize = 11.5.sp)
                        }
                        Switch(
                            checked = autoEnhance,
                            onCheckedChange = { if (!isRunning) autoEnhance = it }
                        )
                    }

                    if (samplePreviews.isNotEmpty()) {
                        Text(stringResource(R.string.batch_photo_preview_label), color = brand.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            samplePreviews.forEach { (name, bmp) ->
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(selectedAspect.ratio ?: 1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, brand.border, RoundedCornerShape(8.dp))
                                    )
                                    Text(name, color = brand.textMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    if (isRunning) {
                        LinearProgressIndicator(
                            progress = { if (targets.isEmpty()) 0f else doneCount.toFloat() / targets.size.toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = stringResource(R.string.batch_photo_progress, doneCount, targets.size),
                            color = brand.textSecondary,
                            fontSize = 12.sp
                        )
                    }

                    resultSummary?.let { res ->
                        Surface(
                            color = brand.positiveGreen.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = brand.positiveGreen, modifier = Modifier.size(18.dp))
                                Text(
                                    text = stringResource(R.string.batch_photo_done, res.succeededCount, res.failedCount),
                                    color = brand.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    val revertible = targets.filter { ProductPhotoEngine.hasOriginalSaved(context, storeId, it.id) }
                    if (revertible.isNotEmpty() && !isRunning) {
                        Text(stringResource(R.string.batch_photo_revert_section), color = brand.textSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        revertible.take(5).forEach { prod ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(prod.name, color = brand.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            ProductPhotoEngine.restoreOriginal(context, storeId, prod.id)
                                                .onSuccess { restored ->
                                                    onRevertProductPhoto(prod.id, restored.savedUri, restored.photoVersion)
                                                }
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.batch_photo_revert_one), fontSize = 11.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (resultSummary == null) {
                Button(
                    onClick = {
                        isRunning = true
                        doneCount = 0
                        scope.launch {
                            val res = ProductPhotoEngine.applyBatchEdit(
                                context = context,
                                storeId = storeId,
                                targets = targets.map { it.id to it.photoUrl },
                                aspectRatio = selectedAspect,
                                autoEnhance = autoEnhance,
                                onProgress = { done, _ -> doneCount = done }
                            )
                            isRunning = false
                            resultSummary = res
                            onCompleted(res)
                        }
                    },
                    enabled = targets.isNotEmpty() && !isRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.accent),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("batch_photo_apply_button")
                ) {
                    Text(stringResource(R.string.batch_photo_apply), color = brand.onAccent, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.batch_photo_close), color = brand.onPrimary)
                }
            }
        },
        dismissButton = {
            if (!isRunning && resultSummary == null) {
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.batch_photo_cancel), color = brand.textMuted)
                }
            }
        }
    )
}
